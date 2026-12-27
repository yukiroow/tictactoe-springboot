package com.svi.tictactoespring.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public class Round {
    @JsonProperty("roundid")
    private UUID roundId;
    private List<Move> moves;

    public Round() {
    }

    public Round(UUID roundId, List<Move> moves) {
        this.roundId = roundId;
        this.moves = moves;
    }

    public UUID getRoundId() {
        return roundId;
    }

    public void setRoundId(UUID roundId) {
        this.roundId = roundId;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }
}
