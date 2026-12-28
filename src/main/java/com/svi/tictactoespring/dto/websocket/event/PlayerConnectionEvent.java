package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.ConnectionState;
import com.svi.tictactoespring.enums.LobbyEventType;

import java.util.UUID;

public class PlayerConnectionEvent extends LobbyEvent {
    @JsonProperty("playerid")
    private final String playerId;
    @JsonProperty("connectionstate")
    private final ConnectionState connectionState;
    @JsonProperty("graceseconds")
    private final Integer graceSeconds;

    public PlayerConnectionEvent(
            LobbyEventType type,
            String lobbyCode,
            UUID roundId,
            String playerId,
            ConnectionState connectionState,
            Integer graceSeconds
    ) {
        super(type, lobbyCode, roundId);
        this.playerId = playerId;
        this.connectionState = connectionState;
        this.graceSeconds = graceSeconds;
    }

    public String getPlayerId() {
        return playerId;
    }

    public ConnectionState getConnectionState() {
        return connectionState;
    }

    public Integer getGraceSeconds() {
        return graceSeconds;
    }
}

