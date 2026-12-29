package com.svi.tictactoespring.dto.websocket.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.enums.LobbyEventType;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;

public class PlayerJoinedEvent extends LobbyEvent {
    @JsonProperty("playerid")
    private final String playerId;
    private final PlayerRole role;
    private final PlayerSlot slot;

    public PlayerJoinedEvent(
            String lobbyCode,
            String playerId,
            PlayerRole role,
            PlayerSlot slot
    ) {
        super(LobbyEventType.PLAYER_JOINED, lobbyCode, null);
        this.playerId = playerId;
        this.role = role;
        this.slot = slot;
    }

    public String getPlayerId() {
        return playerId;
    }

    public PlayerRole getRole() {
        return role;
    }

    public PlayerSlot getSlot() {
        return slot;
    }
}
