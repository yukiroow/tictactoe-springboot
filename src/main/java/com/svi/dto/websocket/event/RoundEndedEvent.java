package com.svi.dto.websocket.event;

import com.svi.enums.LobbyEventType;
import com.svi.enums.MoveSymbol;

import java.util.UUID;

public class RoundEndedEvent extends LobbyEvent {
    private final MoveSymbol winner;
    private final boolean draw;
    private final MoveSymbol[] board;

    public RoundEndedEvent(
            String lobbyCode,
            UUID roundId,
            MoveSymbol winner,
            boolean draw,
            MoveSymbol[] board
    ) {
        super(LobbyEventType.ROUND_ENDED, lobbyCode, roundId);
        this.winner = winner;
        this.draw = draw;
        this.board = board == null ? null : board.clone();
    }

    public MoveSymbol getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return draw;
    }

    public MoveSymbol[] getBoard() {
        return board == null ? null : board.clone();
    }
}

