package com.svi.tictactoespring.dto.websocket.snapshot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.ConnectionState;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.enums.PlayerSlot;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlayerSnapshot {
    @JsonProperty("playerid")
    private final String playerId;
    private final PlayerSlot slot;
    @JsonProperty("connectionstate")
    private final ConnectionState connectionState;
    private final boolean ready;
    @JsonProperty("playagainvote")
    private final boolean playAgainVote;
    @JsonProperty("endgamevote")
    private final boolean endGameVote;
    private final MoveSymbol symbol;

    public PlayerSnapshot(
            String playerId,
            PlayerSlot slot,
            ConnectionState connectionState,
            boolean ready,
            boolean playAgainVote,
            boolean endGameVote,
            MoveSymbol symbol
    ) {
        this.playerId = playerId;
        this.slot = slot;
        this.connectionState = connectionState;
        this.ready = ready;
        this.playAgainVote = playAgainVote;
        this.endGameVote = endGameVote;
        this.symbol = symbol;
    }

    public String getPlayerId() {
        return playerId;
    }

    public PlayerSlot getSlot() {
        return slot;
    }

    public ConnectionState getConnectionState() {
        return connectionState;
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

