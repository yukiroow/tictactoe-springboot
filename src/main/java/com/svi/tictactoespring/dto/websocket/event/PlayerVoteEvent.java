package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyEventType;

import java.util.UUID;

public class PlayerVoteEvent extends LobbyEvent {
    @JsonProperty("playerid")
    private final String playerId;
    private final boolean voted;

    public PlayerVoteEvent(
            LobbyEventType type,
            String lobbyCode,
            UUID roundId,
            String playerId,
            boolean voted
    ) {
        super(type, lobbyCode, roundId);
        this.playerId = playerId;
        this.voted = voted;
    }

    public String getPlayerId() {
        return playerId;
    }

    public boolean isVoted() {
        return voted;
    }
}

