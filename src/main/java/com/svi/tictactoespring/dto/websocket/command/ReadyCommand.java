package com.svi.tictactoespring.dto.websocket.command;

import com.svi.tictactoespring.enums.ReadySignal;
import jakarta.validation.constraints.NotNull;

public class ReadyCommand {
    @NotNull
    private ReadySignal type;

    public ReadyCommand() {
    }

    public ReadyCommand(ReadySignal type) {
        this.type = type;
    }

    public ReadySignal getType() {
        return type;
    }

    public void setType(ReadySignal type) {
        this.type = type;
    }
}
