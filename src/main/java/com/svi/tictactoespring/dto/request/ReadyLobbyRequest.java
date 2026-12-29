package com.svi.tictactoespring.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.enums.ReadySignal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class ReadyLobbyRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("playerid")
    private String playerId;

    @NotNull
    private ReadySignal type;

    public ReadyLobbyRequest() {
    }

    public ReadyLobbyRequest(String playerId, ReadySignal type) {
        this.playerId = playerId;
        this.type = type;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public ReadySignal getType() {
        return type;
    }

    public void setType(ReadySignal type) {
        this.type = type;
    }
}
