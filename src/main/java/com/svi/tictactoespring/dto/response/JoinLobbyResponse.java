package com.svi.tictactoespring.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;

public class JoinLobbyResponse {
    @JsonProperty("playerid")
    private final String playerId;
    private final PlayerRole role;
    private final PlayerSlot slot;
    private final LobbySnapshot snapshot;

    public JoinLobbyResponse(String playerId, PlayerRole role, PlayerSlot slot, LobbySnapshot snapshot) {
        this.playerId = playerId;
        this.role = role;
        this.slot = slot;
        this.snapshot = snapshot;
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

    public LobbySnapshot getSnapshot() {
        return snapshot;
    }
}
