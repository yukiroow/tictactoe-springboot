package com.svi.service.lobby;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.CreateLobbyResponse;
import com.svi.dto.response.JoinLobbyResponse;
import com.svi.dto.response.LeaveLobbyResponse;
import com.svi.dto.websocket.event.LobbyClosedEvent;
import com.svi.dto.websocket.event.PlayerJoinedEvent;
import com.svi.enums.LobbyClosureReason;
import com.svi.enums.LobbyState;
import com.svi.enums.PlayerRole;
import com.svi.enums.PlayerSlot;
import com.svi.exceptions.InvalidRequestException;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.mapper.response.LobbySnapshotMapper;
import com.svi.model.live.LiveLobby;
import com.svi.model.live.LobbyMember;
import com.svi.util.ValidationUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class LobbyMemberService {
    private final LiveLobbyRegistry lobbyRegistry;
    private final LobbySnapshotMapper lobbySnapshotMapper;
    private final ApplicationEventPublisher eventPublisher;

    public LobbyMemberService(
            LiveLobbyRegistry lobbyRegistry,
            LobbySnapshotMapper lobbySnapshotMapper,
            ApplicationEventPublisher eventPublisher
    ) {
        this.lobbyRegistry = lobbyRegistry;
        this.lobbySnapshotMapper = lobbySnapshotMapper;
        this.eventPublisher = eventPublisher;
    }

    public CreateLobbyResponse createLobby(String creatorId) {
        String normalizedCreatorId = ValidationUtil.normalizeUsername(creatorId);
        while (true) {
            String lobbyCode = lobbyRegistry.generateLobbyCode();
            LiveLobby lobby = new LiveLobby(lobbyCode, normalizedCreatorId);
            if (lobbyRegistry.register(lobby)) {
                return new CreateLobbyResponse(
                        lobbyCode, normalizedCreatorId, PlayerRole.PLAYER, PlayerSlot.CREATOR,
                        lobbySnapshotMapper.toSnapshot(lobby)
                );
            }
        }
    }

    public JoinLobbyResponse joinLobby(String lobbyCode, String playerId) {
        LiveLobby lobby = lobbyRegistry.require(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            if (lobby.getCreator().getPlayerId().equals(normalizedPlayerId)) {
                throw new InvalidRequestException(ErrorMessage.LOBBY_CREATOR_CANNOT_JOIN);
            }
            if (findMember(lobby, normalizedPlayerId) != null) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_ALREADY_JOINED);
            }

            LobbyMember member;
            if (lobby.getSecondPlayer() == null) {
                member = new LobbyMember(normalizedPlayerId, PlayerRole.PLAYER, PlayerSlot.SECOND_PLAYER);
                lobby.setSecondPlayer(member);
                lobby.setState(LobbyState.READY);
            } else {
                member = new LobbyMember(normalizedPlayerId, PlayerRole.SPECTATOR, null);
                lobby.getSpectators().put(normalizedPlayerId, member);
            }

            eventPublisher.publishEvent(new PlayerJoinedEvent(
                    lobby.getLobbyCode(), member.getPlayerId(), member.getRole(), member.getSlot()));
            return new JoinLobbyResponse(normalizedPlayerId, member.getRole(), member.getSlot(),
                    lobbySnapshotMapper.toSnapshot(lobby));
        }
    }

    public LeaveLobbyResponse leaveLobby(String lobbyCode, String playerId) {
        LiveLobby lobby = lobbyRegistry.require(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }
            if (member.getRole() != PlayerRole.SPECTATOR) {
                lobby.setState(LobbyState.CLOSED);
                lobbyRegistry.remove(lobby);
                eventPublisher.publishEvent(new LobbyClosedEvent(
                        lobby.getLobbyCode(),
                        lobby.getActiveRound() == null ? null : lobby.getActiveRound().getRoundId(),
                        LobbyClosureReason.PLAYER_LEFT));
                return new LeaveLobbyResponse(lobby.getLobbyCode(), normalizedPlayerId, true);
            }

            lobby.getSpectators().remove(normalizedPlayerId);
            return new LeaveLobbyResponse(lobby.getLobbyCode(), normalizedPlayerId, false);
        }
    }

    private void ensureOpen(LiveLobby lobby) {
        if (lobby.getState() == LobbyState.CLOSED) {
            throw new RecordNotFoundException(
                    ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(lobby.getLobbyCode()));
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
}



