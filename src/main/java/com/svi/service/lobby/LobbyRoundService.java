package com.svi.service.lobby;

import com.svi.constant.ErrorMessage;
import com.svi.dto.websocket.common.RoundPlayer;
import com.svi.dto.websocket.event.MoveRecordedEvent;
import com.svi.dto.websocket.event.PlayerReadyEvent;
import com.svi.dto.websocket.event.PlayAgainVoteEvent;
import com.svi.dto.websocket.event.RoundEndedEvent;
import com.svi.dto.websocket.event.RoundStartedEvent;
import com.svi.dto.websocket.state.LobbySnapshot;
import com.svi.enums.LobbyEventType;
import com.svi.enums.LobbyState;
import com.svi.enums.MoveSymbol;
import com.svi.enums.PlayerRole;
import com.svi.enums.ReadySignal;
import com.svi.enums.RoundState;
import com.svi.exceptions.InvalidRequestException;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.mapper.MoveSnapshotMapper;
import com.svi.mapper.response.LobbySnapshotMapper;
import com.svi.model.Move;
import com.svi.model.live.LiveLobby;
import com.svi.model.live.LiveRound;
import com.svi.model.live.LobbyMember;
import com.svi.repository.LobbyRepository;
import com.svi.repository.PlayerRepository;
import com.svi.repository.RoundRepository;
import com.svi.util.GameRules;
import com.svi.util.ValidationUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class LobbyRoundService {
    private final LiveLobbyRegistry lobbyRegistry;
    private final LobbyRepository lobbyRepository;
    private final PlayerRepository playerRepository;
    private final RoundRepository roundRepository;
    private final LobbySnapshotMapper lobbySnapshotMapper;
    private final MoveSnapshotMapper moveSnapshotMapper;
    private final ApplicationEventPublisher eventPublisher;

    public LobbyRoundService(
            LiveLobbyRegistry lobbyRegistry,
            LobbyRepository lobbyRepository,
            PlayerRepository playerRepository,
            RoundRepository roundRepository,
            LobbySnapshotMapper lobbySnapshotMapper,
            MoveSnapshotMapper moveSnapshotMapper,
            ApplicationEventPublisher eventPublisher
    ) {
        this.lobbyRegistry = lobbyRegistry;
        this.lobbyRepository = lobbyRepository;
        this.playerRepository = playerRepository;
        this.roundRepository = roundRepository;
        this.lobbySnapshotMapper = lobbySnapshotMapper;
        this.moveSnapshotMapper = moveSnapshotMapper;
        this.eventPublisher = eventPublisher;
    }

    public LobbySnapshot readyLobby(String lobbyCode, String playerId, ReadySignal readySignal) {
        LiveLobby lobby = lobbyRegistry.require(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = requirePlayerMember(lobby, normalizedPlayerId);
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
            eventPublisher.publishEvent(new PlayerReadyEvent(lobby.getLobbyCode(), normalizedPlayerId, true));
            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (secondPlayer != null && lobby.getCreator().isReady() && secondPlayer.isReady()
                    && lobby.getActiveRound() == null) {
                LiveRound round = createRound(lobby);
                lobby.setActiveRound(round);
                lobby.setState(LobbyState.PLAYING);
                publishRoundStarted(lobby, round);
            }
            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    public LobbySnapshot makeMove(String lobbyCode, String playerId, String roundId, int location) {
        LiveLobby lobby = lobbyRegistry.require(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);
        UUID requestedRoundId = ValidationUtil.parseRoundId(roundId);

        synchronized (lobby) {
            ensureOpen(lobby);
            requirePlayerMember(lobby, normalizedPlayerId);
            LiveRound round = requireActiveRound(lobby, requestedRoundId);
            MoveSymbol symbol = round.getPlayerSymbols().get(normalizedPlayerId);
            validateMove(location, symbol, round);

            Move move = new Move(normalizedPlayerId, symbol, location, LocalDateTime.now(ZoneOffset.UTC).withNano(0));
            if (round.getMoves().isEmpty()) {
                lobbyRepository.saveLobbyRound(lobby.getLobbyCode(), round.getRoundId());
                playerRepository.savePlayerLobby(lobby.getCreator().getPlayerId(), lobby.getLobbyCode());
                playerRepository.savePlayerLobby(lobby.getSecondPlayer().getPlayerId(), lobby.getLobbyCode());
            }
            roundRepository.saveMove(round.getRoundId(), move);
            round.getMoves().add(move);
            round.getBoard().setCell(location, symbol);

            if (GameRules.hasWinningLine(round.getBoard().getCells(), symbol)) {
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

            eventPublisher.publishEvent(new MoveRecordedEvent(
                    lobby.getLobbyCode(), round.getRoundId(), moveSnapshotMapper.toSnapshot(move),
                    round.getBoard().getCells(), round.getTurn(), round.getState()));
            if (round.getState() == RoundState.COMPLETED) {
                eventPublisher.publishEvent(new RoundEndedEvent(
                        lobby.getLobbyCode(), round.getRoundId(), round.getWinner(), round.isDraw(),
                        round.getBoard().getCells()));
            }
            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    public LobbySnapshot votePlayAgain(String lobbyCode, String playerId) {
        LiveLobby lobby = lobbyRegistry.require(lobbyCode);
        String normalizedPlayerId = ValidationUtil.normalizeUsername(playerId);

        synchronized (lobby) {
            ensureOpen(lobby);
            LobbyMember member = requirePlayerMember(lobby, normalizedPlayerId);
            if (lobby.getState() != LobbyState.ROUND_ENDED
                    || lobby.getActiveRound() == null
                    || lobby.getActiveRound().getState() != RoundState.COMPLETED) {
                throw new InvalidRequestException(ErrorMessage.ROUND_NOT_ENDED.getMessage());
            }
            if (member.isPlayAgainVote()) {
                return lobbySnapshotMapper.toSnapshot(lobby);
            }

            member.setPlayAgainVote(true);
            eventPublisher.publishEvent(new PlayAgainVoteEvent(
                    LobbyEventType.PLAY_AGAIN_VOTE, lobby.getLobbyCode(), lobby.getActiveRound().getRoundId(),
                    normalizedPlayerId, true));
            LobbyMember secondPlayer = lobby.getSecondPlayer();
            if (lobby.getCreator().isPlayAgainVote() && secondPlayer != null && secondPlayer.isPlayAgainVote()) {
                lobby.getCreator().setReady(false);
                secondPlayer.setReady(false);
                lobby.getCreator().setPlayAgainVote(false);
                secondPlayer.setPlayAgainVote(false);
                LiveRound nextRound = createRound(lobby);
                lobby.setActiveRound(nextRound);
                lobby.setState(LobbyState.PLAYING);
                publishRoundStarted(lobby, nextRound);
            }
            return lobbySnapshotMapper.toSnapshot(lobby);
        }
    }

    private LiveRound createRound(LiveLobby lobby) {
        Map<String, MoveSymbol> playerSymbols = new LinkedHashMap<>();
        playerSymbols.put(lobby.getCreator().getPlayerId(), MoveSymbol.X);
        playerSymbols.put(lobby.getSecondPlayer().getPlayerId(), MoveSymbol.O);
        return new LiveRound(UUID.randomUUID(), playerSymbols);
    }

    private LobbyMember requirePlayerMember(LiveLobby lobby, String playerId) {
        LobbyMember member = findMember(lobby, playerId);
        if (member == null || member.getRole() != PlayerRole.PLAYER) {
            throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
        }
        return member;
    }

    private LiveRound requireActiveRound(LiveLobby lobby, UUID requestedRoundId) {
        LiveRound round = lobby.getActiveRound();
        if (round == null || !round.getRoundId().equals(requestedRoundId)) {
            throw new InvalidRequestException(ErrorMessage.STALE_ROUND.getMessage());
        }
        if (lobby.getState() != LobbyState.PLAYING || round.getState() != RoundState.ACTIVE) {
            throw new InvalidRequestException(ErrorMessage.ROUND_NOT_ACTIVE.getMessage());
        }
        return round;
    }

    private void validateMove(int location, MoveSymbol symbol, LiveRound round) {
        if (location < 0 || location > 8) {
            throw new InvalidRequestException(ErrorMessage.INVALID_MOVE_LOCATION.getMessage());
        }
        if (symbol == null) {
            throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
        }
        if (symbol != round.getTurn()) {
            throw new InvalidRequestException(ErrorMessage.NOT_PLAYER_TURN.getMessage());
        }
        if (round.getBoard().getCell(location) != null) {
            throw new InvalidRequestException(ErrorMessage.CELL_OCCUPIED.getMessage());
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

    private void publishRoundStarted(LiveLobby lobby, LiveRound round) {
        List<RoundPlayer> players = List.of(
                new RoundPlayer(lobby.getCreator().getPlayerId(), round.getPlayerSymbols().get(lobby.getCreator().getPlayerId())),
                new RoundPlayer(lobby.getSecondPlayer().getPlayerId(), round.getPlayerSymbols().get(lobby.getSecondPlayer().getPlayerId()))
        );
        eventPublisher.publishEvent(new RoundStartedEvent(
                lobby.getLobbyCode(), round.getRoundId(), players, round.getBoard().getCells(), round.getTurn()));
    }
}


