package com.svi.tictactoespring.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class MoveLobbyRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("playerid")
    private String playerId;

    @NotBlank
    @Pattern(regexp = ValidationPattern.UUID)
    @JsonProperty("roundid")
    private String roundId;

    @NotNull
    @Min(0)
    @Max(8)
    private Integer location;

    public MoveLobbyRequest() {
    }

    public MoveLobbyRequest(String playerId, String roundId, Integer location) {
        this.playerId = playerId;
        this.roundId = roundId;
        this.location = location;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getRoundId() {
        return roundId;
    }

    public void setRoundId(String roundId) {
        this.roundId = roundId;
    }

    public Integer getLocation() {
        return location;
    }

    public void setLocation(Integer location) {
        this.location = location;
    }
}
