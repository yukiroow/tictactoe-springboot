package com.svi.tictactoespring.dto.websocket.event;

import com.svi.tictactoespring.enums.LobbyEventType;

import java.util.UUID;

public class ErrorEvent extends LobbyEvent {
    private final String msg;

    public ErrorEvent(String lobbyCode, UUID roundId, String msg) {
        super(LobbyEventType.ERROR, lobbyCode, roundId);
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}

