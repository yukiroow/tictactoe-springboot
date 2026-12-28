package com.svi.tictactoespring.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.svi.tictactoespring.constant.DateTimeFormat;
import com.svi.tictactoespring.enums.MoveSymbol;

import java.time.LocalDateTime;

public class Move {
    @JsonProperty("playerid")
    private String playerId;
    private MoveSymbol symbol;
    private int location;
    @JsonProperty("datesave")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateTimeFormat.PATTERN, lenient = OptBoolean.FALSE)
    private LocalDateTime dateSave;

    public Move() {
    }

    public Move(String playerId, MoveSymbol symbol, int location, LocalDateTime dateSave) {
        this.playerId = playerId;
        this.symbol = symbol;
        this.location = location;
        this.dateSave = dateSave;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public MoveSymbol getSymbol() {
        return symbol;
    }

    public void setSymbol(MoveSymbol symbol) {
        this.symbol = symbol;
    }

    public int getLocation() {
        return location;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public LocalDateTime getDateSave() {
        return dateSave;
    }

    public void setDateSave(LocalDateTime dateSave) {
        this.dateSave = dateSave;
    }
}
