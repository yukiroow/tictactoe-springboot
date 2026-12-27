package com.svi.tictactoespring.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public class Lobby {
    @JsonProperty("lobbycode")
    private String lobbyCode;
    private List<UUID> rounds;

    public Lobby() {
    }

    public Lobby(String lobbyCode, List<UUID> rounds) {
        this.lobbyCode = lobbyCode;
        this.rounds = rounds;
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }

    public List<UUID> getRounds() {
        return rounds;
    }

    public void setRounds(List<UUID> rounds) {
        this.rounds = rounds;
    }
}
