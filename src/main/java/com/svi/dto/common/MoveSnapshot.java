package com.svi.dto.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.svi.constant.DateTimeFormat;
import com.svi.enums.MoveSymbol;

import java.time.LocalDateTime;

public final class MoveSnapshot {
    @JsonProperty("playerid")
    private final String playerId;
    private final MoveSymbol symbol;
    private final int location;
    @JsonProperty("datesave")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateTimeFormat.PATTERN, lenient = OptBoolean.FALSE)
    private final LocalDateTime dateSave;

    public MoveSnapshot(String playerId, MoveSymbol symbol, int location, LocalDateTime dateSave) {
        this.playerId = playerId;
        this.symbol = symbol;
        this.location = location;
        this.dateSave = dateSave;
    }

    public String getPlayerId() {
        return playerId;
    }

    public MoveSymbol getSymbol() {
        return symbol;
    }

    public int getLocation() {
        return location;
    }

    public LocalDateTime getDateSave() {
        return dateSave;
    }
}
