package com.svi.tictactoespring.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class JoinLobbyRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("playerid")
    private String playerId;

    public JoinLobbyRequest() {
    }

    public JoinLobbyRequest(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
