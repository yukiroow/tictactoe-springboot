package com.svi.tictactoespring.dto.websocket.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.enums.PlayerRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class JoinCommand {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("playerid")
    private String playerId;

    @NotNull
    private PlayerRole role;

    public JoinCommand() {
    }

    public JoinCommand(String playerId, PlayerRole role) {
        this.playerId = playerId;
        this.role = role;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public PlayerRole getRole() {
        return role;
    }

    public void setRole(PlayerRole role) {
        this.role = role;
    }
}
