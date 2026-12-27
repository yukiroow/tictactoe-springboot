package com.svi.tictactoespring.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Player {
    @JsonProperty("playerid")
    private String playerId;
    private List<String> lobbies;

    public Player() {
    }

    public Player(String playerId, List<String> lobbies) {
        this.playerId = playerId;
        this.lobbies = lobbies;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public List<String> getLobbies() {
        return lobbies;
    }

    public void setLobbies(List<String> lobbies) {
        this.lobbies = lobbies;
    }
}
