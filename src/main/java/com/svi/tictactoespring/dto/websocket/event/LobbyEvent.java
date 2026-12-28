package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyEventType;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class LobbyEvent {
    private final LobbyEventType type;
    @JsonProperty("lobbycode")
    private final String lobbyCode;
    @JsonProperty("roundid")
    private final UUID roundId;

    protected LobbyEvent(LobbyEventType type, String lobbyCode, UUID roundId) {
        this.type = type;
        this.lobbyCode = lobbyCode;
        this.roundId = roundId;
    }

    public LobbyEventType getType() {
        return type;
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public UUID getRoundId() {
        return roundId;
    }
}
