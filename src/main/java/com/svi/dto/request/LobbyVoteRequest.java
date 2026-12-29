package com.svi.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.constant.ValidationPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class LobbyVoteRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("playerid")
    private String playerId;

    public LobbyVoteRequest() {
    }

    public LobbyVoteRequest(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
