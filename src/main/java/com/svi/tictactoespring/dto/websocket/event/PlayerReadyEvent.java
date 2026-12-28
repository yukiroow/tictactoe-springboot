package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyEventType;

public class PlayerReadyEvent extends LobbyEvent {
    @JsonProperty("playerid")
    private final String playerId;
    private final boolean ready;

    public PlayerReadyEvent(String lobbyCode, String playerId, boolean ready) {
        super(LobbyEventType.PLAYER_READY, lobbyCode, null);
        this.playerId = playerId;
        this.ready = ready;
    }

    public String getPlayerId() {
        return playerId;
    }

    public boolean isReady() {
        return ready;
    }
}

