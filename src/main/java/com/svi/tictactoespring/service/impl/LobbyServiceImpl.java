package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.JoinLobbyResponse;
import com.svi.tictactoespring.dto.response.LeaveLobbyResponse;
import com.svi.tictactoespring.dto.websocket.common.RoundPlayer;
import com.svi.tictactoespring.dto.websocket.event.LobbyClosedEvent;
import com.svi.tictactoespring.dto.websocket.event.LobbyEvent;
import com.svi.tictactoespring.dto.websocket.event.MoveRecordedEvent;
import com.svi.tictactoespring.dto.websocket.event.PlayerJoinedEvent;
import com.svi.tictactoespring.dto.websocket.event.PlayerReadyEvent;
import com.svi.tictactoespring.dto.websocket.event.PlayerVoteEvent;
import com.svi.tictactoespring.dto.websocket.event.RoundEndedEvent;
import com.svi.tictactoespring.dto.websocket.event.RoundStartedEvent;
import com.svi.tictactoespring.enums.LobbyState;
import com.svi.tictactoespring.enums.LobbyClosureReason;
import com.svi.tictactoespring.enums.LobbyEventType;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.ReadySignal;
import com.svi.tictactoespring.enums.RoundState;
import com.svi.tictactoespring.exceptions.InvalidRequestException;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.model.live.LiveLobby;
import com.svi.tictactoespring.model.live.LiveRound;
import com.svi.tictactoespring.model.live.LobbyMember;
import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.mapper.response.LobbySnapshotMapper;
import com.svi.tictactoespring.repository.LobbyRepository;
import com.svi.tictactoespring.repository.PlayerRepository;
import com.svi.tictactoespring.repository.RoundRepository;
import com.svi.tictactoespring.service.LobbyService;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.List;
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
    private final PlayerRepository playerRepository;
    private final RoundRepository roundRepository;
    private final LobbySnapshotMapper lobbySnapshotMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, LiveLobby> liveLobbies = new ConcurrentHashMap<>();

    public LobbyServiceImpl(
            LobbyRepository lobbyRepository,
            PlayerRepository playerRepository,
            RoundRepository roundRepository,
            LobbySnapshotMapper lobbySnapshotMapper,
            ApplicationEventPublisher eventPublisher
    ) {
        this.lobbyRepository = lobbyRepository;
        this.playerRepository = playerRepository;
        this.roundRepository = roundRepository;
        this.lobbySnapshotMapper = lobbySnapshotMapper;
        this.eventPublisher = eventPublisher;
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
            boolean newlyJoined = member == null;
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

            if (newlyJoined) {
                PlayerJoinedEvent event = new PlayerJoinedEvent(
                        lobby.getLobbyCode(), member.getPlayerId(), member.getRole(), member.getSlot()
                );
                publish(event);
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
                LobbyClosedEvent event = new LobbyClosedEvent(
                        lobby.getLobbyCode(),
                        lobby.getActiveRound() == null ? null : lobby.getActiveRound().getRoundId(),
                        LobbyClosureReason.PLAYER_LEFT
                );
                publish(event);
                return new LeaveLobbyResponse(lobby.getLobbyCode(), normalizedPlayerId, true);
            }

            if (lobby.getSpectators().remove(normalizedPlayerId) == null) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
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
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }
            if (readySignal != ReadySignal.READY_TO_PLAY) {
                throw new InvalidRequestException(ErrorMessage.INVALID_READY_SIGNAL.getMessage());
            }
            if (member.isReady()) {
                return lobbySnapshotMapper.toSnapshot(lobby);
            }
            if (lobby.getState() != LobbyState.WAITING && lobby.getState() != LobbyState.READY) {
                throw new InvalidRequestException(ErrorMessage.LOBBY_NOT_READY.getMessage());
            }

            member.setReady(true);
            PlayerReadyEvent playerReadyEvent = new PlayerReadyEvent(
                    lobby.getLobbyCode(), normalizedPlayerId, true
            );
            publish(playerReadyEvent);
            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (secondPlayer != null && lobby.getCreator().isReady() && secondPlayer.isReady()
                    && lobby.getActiveRound() == null) {
                Map<String, MoveSymbol> playerSymbols = new LinkedHashMap<>();
                playerSymbols.put(lobby.getCreator().getPlayerId(), MoveSymbol.X);
                playerSymbols.put(secondPlayer.getPlayerId(), MoveSymbol.O);
                lobby.setActiveRound(new LiveRound(UUID.randomUUID(), playerSymbols));
                lobby.setState(LobbyState.PLAYING);
                publishRoundStarted(lobby, lobby.getActiveRound());
            }

            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    @Override
    public LobbySnapshot makeMove(String lobbyCode, String playerId, String roundId, int location) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);
        UUID requestedRoundId = ValidationUtil.parseRoundId(roundId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null || member.getRole() != PlayerRole.PLAYER) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }
            if (location < 0 || location > 8) {
                throw new InvalidRequestException(ErrorMessage.INVALID_MOVE_LOCATION.getMessage());
            }

            LiveRound round = lobby.getActiveRound();
            if (round == null || !round.getRoundId().equals(requestedRoundId)) {
                throw new InvalidRequestException(ErrorMessage.STALE_ROUND.getMessage());
            }
            if (lobby.getState() != LobbyState.PLAYING || round.getState() != RoundState.ACTIVE) {
                throw new InvalidRequestException(ErrorMessage.ROUND_NOT_ACTIVE.getMessage());
            }

            MoveSymbol symbol = round.getPlayerSymbols().get(normalizedPlayerId);
            if (symbol == null) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }
            if (symbol != round.getTurn()) {
                throw new InvalidRequestException(ErrorMessage.NOT_PLAYER_TURN.getMessage());
            }
            if (round.getBoard().getCell(location) != null) {
                throw new InvalidRequestException(ErrorMessage.CELL_OCCUPIED.getMessage());
            }

            LocalDateTime saveTime = LocalDateTime.now(ZoneOffset.UTC).withNano(0);
            Move move = new Move(normalizedPlayerId, symbol, location, saveTime);
            if (round.getMoves().isEmpty()) {
                lobbyRepository.saveLobbyRound(lobby.getLobbyCode(), round.getRoundId());
                playerRepository.savePlayerLobby(lobby.getCreator().getPlayerId(), lobby.getLobbyCode());
                playerRepository.savePlayerLobby(lobby.getSecondPlayer().getPlayerId(), lobby.getLobbyCode());
                roundRepository.saveMove(round.getRoundId(), move);
            } else {
                roundRepository.saveMove(round.getRoundId(), move);
            }

            round.getMoves().add(move);
            round.getBoard().setCell(location, symbol);
            if (hasWinningLine(round.getBoard().getCells(), symbol)) {
                round.setWinner(symbol);
                round.setState(RoundState.COMPLETED);
                lobby.setState(LobbyState.ROUND_ENDED);
            } else if (round.getMoves().size() == 9) {
                round.setDraw(true);
                round.setState(RoundState.COMPLETED);
                lobby.setState(LobbyState.ROUND_ENDED);
            } else {
                round.setTurn(symbol == MoveSymbol.X ? MoveSymbol.O : MoveSymbol.X);
            }

            MoveRecordedEvent moveEvent = new MoveRecordedEvent(
                    lobby.getLobbyCode(), round.getRoundId(), move, round.getBoard().getCells(),
                    round.getTurn(), round.getState()
            );
            publish(moveEvent);
            if (round.getState() == RoundState.COMPLETED) {
                RoundEndedEvent roundEndedEvent = new RoundEndedEvent(
                        lobby.getLobbyCode(), round.getRoundId(), round.getWinner(), round.isDraw(),
                        round.getBoard().getCells()
                );
                publish(roundEndedEvent);
            }

            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    private boolean hasWinningLine(MoveSymbol[] cells, MoveSymbol symbol) {
        int[][] lines = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };
        for (int[] line : lines) {
            if (cells[line[0]] == symbol && cells[line[1]] == symbol && cells[line[2]] == symbol) {
                return true;
            }
        }
        return false;
    }

    @Override
    public LobbySnapshot votePlayAgain(String lobbyCode, String playerId) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null || member.getRole() != PlayerRole.PLAYER) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }
            if (lobby.getState() != LobbyState.ROUND_ENDED
                    || lobby.getActiveRound() == null
                    || lobby.getActiveRound().getState() != RoundState.COMPLETED) {
                throw new InvalidRequestException(ErrorMessage.ROUND_NOT_ENDED.getMessage());
            }

            if (member.isPlayAgainVote()) {
                return lobbySnapshotMapper.toSnapshot(lobby);
            }
            member.setPlayAgainVote(true);
            PlayerVoteEvent voteEvent = new PlayerVoteEvent(
                    LobbyEventType.PLAY_AGAIN_VOTE, lobby.getLobbyCode(), lobby.getActiveRound().getRoundId(),
                    normalizedPlayerId, true
            );
            publish(voteEvent);

            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (lobby.getCreator().isPlayAgainVote() && secondPlayer != null && secondPlayer.isPlayAgainVote()) {
                lobby.getCreator().setReady(false);
                secondPlayer.setReady(false);
                lobby.getCreator().setPlayAgainVote(false);
                secondPlayer.setPlayAgainVote(false);
                lobby.getCreator().setEndGameVote(false);
                secondPlayer.setEndGameVote(false);

                Map<String, MoveSymbol> playerSymbols = new LinkedHashMap<>();
                playerSymbols.put(lobby.getCreator().getPlayerId(), MoveSymbol.X);
                playerSymbols.put(secondPlayer.getPlayerId(), MoveSymbol.O);
                LiveRound nextRound = new LiveRound(UUID.randomUUID(), playerSymbols);
                lobby.setActiveRound(nextRound);
                lobby.setState(LobbyState.PLAYING);
                publishRoundStarted(lobby, nextRound);
            }

            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    @Override
    public LobbySnapshot voteEndLobby(String lobbyCode, String playerId) {
        LiveLobby lobby = requireLiveLobby(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = findMember(lobby, normalizedPlayerId);
            if (member == null || member.getRole() != PlayerRole.PLAYER) {
                throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
            }

            if (!member.isEndGameVote()) {
                member.setEndGameVote(true);
                PlayerVoteEvent voteEvent = new PlayerVoteEvent(
                        LobbyEventType.END_GAME_VOTE,
                        lobby.getLobbyCode(),
                        lobby.getActiveRound() == null ? null : lobby.getActiveRound().getRoundId(),
                        normalizedPlayerId,
                        true
                );
                publish(voteEvent);
            }
            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (lobby.getCreator().isEndGameVote() && secondPlayer != null && secondPlayer.isEndGameVote()) {
                lobby.setState(LobbyState.CLOSED);
                liveLobbies.remove(lobby.getLobbyCode().toLowerCase(), lobby);
                LobbyClosedEvent closedEvent = new LobbyClosedEvent(
                        lobby.getLobbyCode(),
                        lobby.getActiveRound() == null ? null : lobby.getActiveRound().getRoundId(),
                        LobbyClosureReason.MUTUAL_AGREEMENT
                );
                publish(closedEvent);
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
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(lobbyCode)));
    }

    private void ensureOpen(LiveLobby lobby) {
        if (lobby.getState() == LobbyState.CLOSED) {
            throw new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(lobby.getLobbyCode()));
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

    private void publishRoundStarted(LiveLobby lobby, LiveRound round) {
        List<RoundPlayer> players = lobby.getCreator() == null || lobby.getSecondPlayer() == null
                ? List.of()
                : List.of(
                new RoundPlayer(lobby.getCreator().getPlayerId(), round.getPlayerSymbols().get(lobby.getCreator().getPlayerId())),
                new RoundPlayer(lobby.getSecondPlayer().getPlayerId(), round.getPlayerSymbols().get(lobby.getSecondPlayer().getPlayerId()))
        );
        RoundStartedEvent event = new RoundStartedEvent(
                lobby.getLobbyCode(), round.getRoundId(), players, round.getBoard().getCells(), round.getTurn()
        );
        publish(event);
    }

    private void publish(LobbyEvent event) {
        eventPublisher.publishEvent(event);
    }
}
