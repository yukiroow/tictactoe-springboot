package com.svi.tictactoespring.dto.websocket.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class MoveCommand {
    @NotBlank
    @Pattern(regexp = ValidationPattern.UUID)
    @JsonProperty("roundid")
    private String roundId;

    @NotNull
    @Min(0)
    @Max(8)
    private Integer location;

    public MoveCommand() {
    }

    public MoveCommand(String roundId, Integer location) {
        this.roundId = roundId;
        this.location = location;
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
