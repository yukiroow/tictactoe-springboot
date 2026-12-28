package com.svi.tictactoespring.dto.websocket.snapshot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyState;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.RoundState;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LobbySnapshot {
    private final LobbyState state;
    private final List<PlayerSnapshot> players;
    @JsonProperty("roundid")
    private final UUID roundId;
    private final MoveSymbol[] board;
    private final MoveSymbol turn;
    @JsonProperty("roundstate")
    private final RoundState roundState;
    private final MoveSymbol winner;
    private final Boolean draw;
    @JsonProperty("graceseconds")
    private final Integer graceSeconds;

    public LobbySnapshot(
            LobbyState state,
            List<PlayerSnapshot> players,
            UUID roundId,
            MoveSymbol[] board,
            MoveSymbol turn,
            RoundState roundState,
            MoveSymbol winner,
            Boolean draw,
            Integer graceSeconds
    ) {
        this.state = state;
        this.players = List.copyOf(players);
        this.roundId = roundId;
        this.board = board == null ? null : board.clone();
        this.turn = turn;
        this.roundState = roundState;
        this.winner = winner;
        this.draw = draw;
        this.graceSeconds = graceSeconds;
    }

    public LobbyState getState() {
        return state;
    }

    public List<PlayerSnapshot> getPlayers() {
        return players;
    }

    public UUID getRoundId() {
        return roundId;
    }

    public MoveSymbol[] getBoard() {
        return board == null ? null : board.clone();
    }

    public MoveSymbol getTurn() {
        return turn;
    }

    public RoundState getRoundState() {
        return roundState;
    }

    public MoveSymbol getWinner() {
        return winner;
    }

    public Boolean getDraw() {
        return draw;
    }

    public Integer getGraceSeconds() {
        return graceSeconds;
    }
}

