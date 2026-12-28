package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyEventType;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.RoundState;
import com.svi.tictactoespring.model.Move;

import java.util.UUID;

public class MoveRecordedEvent extends LobbyEvent {
    private final Move move;
    private final MoveSymbol[] board;
    private final MoveSymbol turn;
    @JsonProperty("roundstate")
    private final RoundState roundState;

    public MoveRecordedEvent(
            String lobbyCode,
            UUID roundId,
            Move move,
            MoveSymbol[] board,
            MoveSymbol turn,
            RoundState roundState
    ) {
        super(LobbyEventType.MOVE_RECORDED, lobbyCode, roundId);
        this.move = move;
        this.board = board == null ? null : board.clone();
        this.turn = turn;
        this.roundState = roundState;
    }

    public Move getMove() {
        return move;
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
}

