package com.svi.tictactoespring.model.live;

import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.RoundState;
import com.svi.tictactoespring.model.Move;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LiveRound {
    private final UUID roundId;
    private final Map<String, MoveSymbol> playerSymbols;
    private final Board board = new Board();
    private final List<Move> moves = new ArrayList<>();
    private MoveSymbol turn = MoveSymbol.X;
    private RoundState state = RoundState.ACTIVE;
    private MoveSymbol winner;
    private boolean draw;
    private boolean historyInitialized;

    public LiveRound(UUID roundId, Map<String, MoveSymbol> playerSymbols) {
        this.roundId = roundId;
        this.playerSymbols = Collections.unmodifiableMap(new LinkedHashMap<>(playerSymbols));
    }

    public UUID getRoundId() {
        return roundId;
    }

    public Map<String, MoveSymbol> getPlayerSymbols() {
        return playerSymbols;
    }

    public Board getBoard() {
        return board;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public MoveSymbol getTurn() {
        return turn;
    }

    public void setTurn(MoveSymbol turn) {
        this.turn = turn;
    }

    public RoundState getState() {
        return state;
    }

    public void setState(RoundState state) {
        this.state = state;
    }

    public MoveSymbol getWinner() {
        return winner;
    }

    public void setWinner(MoveSymbol winner) {
        this.winner = winner;
    }

    public boolean isDraw() {
        return draw;
    }

    public void setDraw(boolean draw) {
        this.draw = draw;
    }

    public boolean isHistoryInitialized() {
        return historyInitialized;
    }

    public void setHistoryInitialized(boolean historyInitialized) {
        this.historyInitialized = historyInitialized;
    }
}
