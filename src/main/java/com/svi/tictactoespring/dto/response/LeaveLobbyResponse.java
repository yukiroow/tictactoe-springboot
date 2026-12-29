package com.svi.tictactoespring.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LeaveLobbyResponse {
    @JsonProperty("lobbycode")
    private final String lobbyCode;
    @JsonProperty("playerid")
    private final String playerId;
    private final boolean closed;

    public LeaveLobbyResponse(String lobbyCode, String playerId, boolean closed) {
        this.lobbyCode = lobbyCode;
        this.playerId = playerId;
        this.closed = closed;
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public String getPlayerId() {
        return playerId;
    }

    public boolean isClosed() {
        return closed;
    }
}
