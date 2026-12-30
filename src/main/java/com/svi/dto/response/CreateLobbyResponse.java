package com.svi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.svi.dto.websocket.state.LobbySnapshot;
import com.svi.enums.PlayerRole;
import com.svi.enums.PlayerSlot;

public class CreateLobbyResponse {
    @JsonProperty("lobbycode")
    private String lobbyCode;
    @JsonProperty("playerid")
    private String playerId;
    private PlayerRole role;
    private PlayerSlot slot;
    private LobbySnapshot snapshot;

    public CreateLobbyResponse() {
    }

    public CreateLobbyResponse(String lobbyCode, String playerId, PlayerRole role, PlayerSlot slot,
                               LobbySnapshot snapshot) {
        this.lobbyCode = lobbyCode;
        this.playerId = playerId;
        this.role = role;
        this.slot = slot;
        this.snapshot = snapshot;
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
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
