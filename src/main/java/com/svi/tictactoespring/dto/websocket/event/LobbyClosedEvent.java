package com.svi.tictactoespring.dto.websocket.event;

import com.svi.tictactoespring.enums.LobbyClosureReason;
import com.svi.tictactoespring.enums.LobbyEventType;

import java.util.UUID;

public class LobbyClosedEvent extends LobbyEvent {
    private final LobbyClosureReason reason;

    public LobbyClosedEvent(String lobbyCode, UUID roundId, LobbyClosureReason reason) {
        super(LobbyEventType.LOBBY_CLOSED, lobbyCode, roundId);
        this.reason = reason;
    }

    public LobbyClosureReason getReason() {
        return reason;
    }
}

