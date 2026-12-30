package com.svi.dto.websocket.state;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.enums.MoveSymbol;
import com.svi.enums.PlayerRole;
import com.svi.enums.PlayerSlot;

public class PlayerSnapshot {
    @JsonProperty("playerid")
    private final String playerId;
    private final PlayerRole role;
    private final PlayerSlot slot;
    private final boolean ready;
    @JsonProperty("playagainvote")
    private final boolean playAgainVote;
    private final MoveSymbol symbol;

    public PlayerSnapshot(
            String playerId,
            PlayerRole role,
            PlayerSlot slot,
            boolean ready,
            boolean playAgainVote,
            MoveSymbol symbol
    ) {
        this.playerId = playerId;
        this.role = role;
        this.slot = slot;
        this.ready = ready;
        this.playAgainVote = playAgainVote;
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

    public MoveSymbol getSymbol() {
        return symbol;
    }
}

