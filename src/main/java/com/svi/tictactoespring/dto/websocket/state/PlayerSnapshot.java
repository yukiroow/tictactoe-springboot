package com.svi.tictactoespring.dto.websocket.state;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;

public class PlayerSnapshot {
    @JsonProperty("playerid")
    private final String playerId;
    private final PlayerRole role;
    private final PlayerSlot slot;
    private final boolean ready;
    @JsonProperty("playagainvote")
    private final boolean playAgainVote;
    @JsonProperty("endgamevote")
    private final boolean endGameVote;
    private final MoveSymbol symbol;

    public PlayerSnapshot(
            String playerId,
            PlayerRole role,
            PlayerSlot slot,
            boolean ready,
            boolean playAgainVote,
            boolean endGameVote,
            MoveSymbol symbol
    ) {
        this.playerId = playerId;
        this.role = role;
        this.slot = slot;
        this.ready = ready;
        this.playAgainVote = playAgainVote;
        this.endGameVote = endGameVote;
        this.symbol = symbol;
    }

    public String getPlayerId() {
        return playerId;
    }

    public PlayerRole getRole() {
        return role;
    }

    public PlayerSlot getSlot() {
        return slot;
    }

    public boolean isReady() {
        return ready;
    }

    public boolean isPlayAgainVote() {
        return playAgainVote;
    }

    public boolean isEndGameVote() {
        return endGameVote;
    }

    public MoveSymbol getSymbol() {
        return symbol;
    }
}

