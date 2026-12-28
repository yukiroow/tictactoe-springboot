package com.svi.tictactoespring.dto.websocket.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.MoveSymbol;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoundPlayer {
    @JsonProperty("playerid")
    private final String playerId;
    private final MoveSymbol symbol;

    public RoundPlayer(String playerId, MoveSymbol symbol) {
        this.playerId = playerId;
        this.symbol = symbol;
    }

    public String getPlayerId() {
        return playerId;
    }

    public MoveSymbol getSymbol() {
        return symbol;
    }
}

