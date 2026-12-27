package com.svi.tictactoespring.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateLobbyResponse {
    @JsonProperty("lobbycode")
    private String lobbyCode;

    public CreateLobbyResponse() {
    }

    public CreateLobbyResponse(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
}
