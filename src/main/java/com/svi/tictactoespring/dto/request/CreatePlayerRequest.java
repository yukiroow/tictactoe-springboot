package com.svi.tictactoespring.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.constant.ValidationPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreatePlayerRequest {
    @NotBlank
    @Pattern(regexp = ValidationPattern.USERNAME)
    @JsonProperty("username")
    @JsonAlias("playerid")
    private String username;

    public CreatePlayerRequest() {
    }

    public CreatePlayerRequest(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
