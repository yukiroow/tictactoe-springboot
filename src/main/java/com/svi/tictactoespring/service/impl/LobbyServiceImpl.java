package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.JoinLobbyResponse;
import com.svi.tictactoespring.dto.response.LeaveLobbyResponse;
import com.svi.tictactoespring.enums.LobbyState;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.ReadySignal;
import com.svi.tictactoespring.exceptions.InvalidRequestException;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.model.live.LiveLobby;
import com.svi.tictactoespring.model.live.LiveRound;
import com.svi.tictactoespring.model.live.LobbyMember;
import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.mapper.response.LobbySnapshotMapper;
import com.svi.tictactoespring.repository.LobbyRepository;
import com.svi.tictactoespring.service.LobbyService;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class LobbyServiceImpl implements LobbyService {
    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    private final LobbyRepository lobbyRepository;
    private final LobbySnapshotMapper lobbySnapshotMapper;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, LiveLobby> liveLobbies = new ConcurrentHashMap<>();

    public LobbyServiceImpl(LobbyRepository lobbyRepository, LobbySnapshotMapper lobbySnapshotMapper) {
        this.lobbyRepository = lobbyRepository;
        this.lobbySnapshotMapper = lobbySnapshotMapper;
    }

    @Override
    public synchronized String createLobby(String creatorId) {
        String normalizedCreatorId = ValidationUtil.normalizeUsername(creatorId);
        while (true) {
            String lobbyCode = generateLobbyCode();
            if (isCodeInUse(lobbyCode)) {
                continue;
            }

            LiveLobby liveLobby = new LiveLobby(lobbyCode, normalizedCreatorId);
            if (liveLobbies.putIfAbsent(lobbyCode.toLowerCase(), liveLobby) == null) {
                return lobbyCode;
            }
        }
    }

    @Override
    public JoinLobbyResponse joinLobby(String lobbyCode, String playerId) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null) {
                if (lobby.getSecondPlayer() == null) {
                    member = new LobbyMember(normalizedPlayerId, PlayerRole.PLAYER, PlayerSlot.SECOND_PLAYER);
                    lobby.setSecondPlayer(member);
                    lobby.setState(LobbyState.READY);
                } else {
                    member = new LobbyMember(normalizedPlayerId, PlayerRole.SPECTATOR, null);
                    lobby.getSpectators().put(normalizedPlayerId, member);
                }
            }

            return new JoinLobbyResponse(
                    normalizedPlayerId,
                    member.getRole(),
                    member.getSlot(),
                    lobbySnapshotMapper.toSnapshot(lobby)
            );
        }
    }

    @Override
    public LeaveLobbyResponse leaveLobby(String lobbyCode, String playerId) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            boolean closesLobby = lobby.getCreator().getPlayerId().equals(normalizedPlayerId)
                    || (lobby.getSecondPlayer() != null
                    && lobby.getSecondPlayer().getPlayerId().equals(normalizedPlayerId));
            if (closesLobby) {
                lobby.setState(LobbyState.CLOSED);
                liveLobbies.remove(lobby.getLobbyCode().toLowerCase(), lobby);
                return new LeaveLobbyResponse(lobby.getLobbyCode(), normalizedPlayerId, true);
            }

            if (lobby.getSpectators().remove(normalizedPlayerId) == null) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY);
            }
            return new LeaveLobbyResponse(lobby.getLobbyCode(), normalizedPlayerId, false);
        }
    }

    @Override
    public LobbySnapshot readyLobby(String lobbyCode, String playerId, ReadySignal readySignal) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null || member.getRole() != PlayerRole.PLAYER) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY);
            }
            if (readySignal != ReadySignal.READY_TO_PLAY) {
                throw new InvalidRequestException(ErrorMessage.INVALID_READY_SIGNAL);
            }
            if (member.isReady()) {
                return lobbySnapshotMapper.toSnapshot(lobby);
            }
            if (lobby.getState() != LobbyState.WAITING && lobby.getState() != LobbyState.READY) {
                throw new InvalidRequestException(ErrorMessage.LOBBY_NOT_READY);
            }

            member.setReady(true);
            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (secondPlayer != null && lobby.getCreator().isReady() && secondPlayer.isReady()
                    && lobby.getActiveRound() == null) {
                Map<String, MoveSymbol> playerSymbols = new LinkedHashMap<>();
                playerSymbols.put(lobby.getCreator().getPlayerId(), MoveSymbol.X);
                playerSymbols.put(secondPlayer.getPlayerId(), MoveSymbol.O);
                lobby.setActiveRound(new LiveRound(UUID.randomUUID(), playerSymbols));
                lobby.setState(LobbyState.PLAYING);
            }

            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    @Override
    public Optional<LiveLobby> findLiveLobby(String lobbyCode) {
        if (lobbyCode == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(liveLobbies.get(lobbyCode.toLowerCase()));
    }

    private LiveLobby requireLiveLobby(String lobbyCode) {
        String validatedLobbyCode = ValidationUtil.validateLobbyCode(lobbyCode);
        return findLiveLobby(validatedLobbyCode)
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.formatted(lobbyCode)));
    }

    private void ensureOpen(LiveLobby lobby) {
        if (lobby.getState() == LobbyState.CLOSED) {
            throw new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.formatted(lobby.getLobbyCode()));
        }
    }

    private LobbyMember findMember(LiveLobby lobby, String playerId) {
        if (lobby.getCreator().getPlayerId().equals(playerId)) {
            return lobby.getCreator();
        }
        LobbyMember secondPlayer = lobby.getSecondPlayer();
        if (secondPlayer != null && secondPlayer.getPlayerId().equals(playerId)) {
            return secondPlayer;
        }
        return lobby.getSpectators().get(playerId);
    }

    private boolean isCodeInUse(String lobbyCode) {
        String normalizedCode = lobbyCode.toLowerCase();
        return liveLobbies.containsKey(normalizedCode)
                || lobbyRepository.getLobbyCodes().stream()
                .anyMatch(existingCode -> existingCode.equalsIgnoreCase(lobbyCode));
    }

    private String generateLobbyCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int index = 0; index < CODE_LENGTH; index++) {
            code.append(CODE_CHARACTERS.charAt(random.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }
}
