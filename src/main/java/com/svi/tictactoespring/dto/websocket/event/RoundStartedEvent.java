package com.svi.tictactoespring.dto.websocket.event;

import com.svi.tictactoespring.dto.websocket.common.RoundPlayer;
import com.svi.tictactoespring.enums.LobbyEventType;
import com.svi.tictactoespring.enums.MoveSymbol;

import java.util.List;
import java.util.UUID;

public class RoundStartedEvent extends LobbyEvent {
    private final List<RoundPlayer> players;
    private final MoveSymbol[] board;
    private final MoveSymbol turn;

    public RoundStartedEvent(
            String lobbyCode,
            UUID roundId,
            List<RoundPlayer> players,
            MoveSymbol[] board,
            MoveSymbol turn
    ) {
        super(LobbyEventType.ROUND_STARTED, lobbyCode, roundId);
        this.players = List.copyOf(players);
        this.board = board == null ? null : board.clone();
        this.turn = turn;
    }

    public List<RoundPlayer> getPlayers() {
        return players;
    }

    public MoveSymbol[] getBoard() {
        return board == null ? null : board.clone();
    }

    public MoveSymbol getTurn() {
        return turn;
    }
}

