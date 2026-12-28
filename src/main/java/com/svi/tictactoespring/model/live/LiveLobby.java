package com.svi.tictactoespring.model.live;

import com.svi.tictactoespring.enums.LobbyState;
import com.svi.tictactoespring.enums.PlayerRole;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

public class LiveLobby {
    private final String lobbyCode;
    private final LobbyMember creator;
    private LobbyMember secondPlayer;
    private final Map<String, LobbyMember> spectators = new HashMap<>();
    private LiveRound activeRound;
    private LobbyState state = LobbyState.WAITING;
    private LobbyState stateBeforeReconnect;
    private Instant reconnectDeadline;
    private ScheduledFuture<?> disconnectTimer;

    public LiveLobby(String lobbyCode, String creatorId) {
        this.lobbyCode = lobbyCode;
        this.creator = new LobbyMember(creatorId, PlayerRole.PLAYER);
    }

    public String getLobbyCode() {
        return lobbyCode;
    }

    public LobbyMember getCreator() {
        return creator;
    }

    public LobbyMember getSecondPlayer() {
        return secondPlayer;
    }

    public void setSecondPlayer(LobbyMember secondPlayer) {
        this.secondPlayer = secondPlayer;
    }

    public Map<String, LobbyMember> getSpectators() {
        return spectators;
    }

    public LiveRound getActiveRound() {
        return activeRound;
    }

    public void setActiveRound(LiveRound activeRound) {
        this.activeRound = activeRound;
    }

    public LobbyState getState() {
        return state;
    }

    public void setState(LobbyState state) {
        this.state = state;
    }

    public LobbyState getStateBeforeReconnect() {
        return stateBeforeReconnect;
    }

    public void setStateBeforeReconnect(LobbyState stateBeforeReconnect) {
        this.stateBeforeReconnect = stateBeforeReconnect;
    }

    public Instant getReconnectDeadline() {
        return reconnectDeadline;
    }

    public void setReconnectDeadline(Instant reconnectDeadline) {
        this.reconnectDeadline = reconnectDeadline;
    }

    public ScheduledFuture<?> getDisconnectTimer() {
        return disconnectTimer;
    }

    public void setDisconnectTimer(ScheduledFuture<?> disconnectTimer) {
        this.disconnectTimer = disconnectTimer;
    }
}
