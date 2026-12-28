package com.svi.tictactoespring.model.live;

import com.svi.tictactoespring.enums.ConnectionState;
import com.svi.tictactoespring.enums.PlayerRole;

public class LobbyMember {
    private final String playerId;
    private final PlayerRole role;
    private String sessionId;
    private ConnectionState connectionState = ConnectionState.DISCONNECTED;
    private boolean ready;
    private boolean playAgainVote;
    private boolean endGameVote;

    public LobbyMember(String playerId, PlayerRole role) {
        this.playerId = playerId;
        this.role = role;
    }

    public String getPlayerId() {
        return playerId;
    }

    public PlayerRole getRole() {
        return role;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public ConnectionState getConnectionState() {
        return connectionState;
    }

    public void setConnectionState(ConnectionState connectionState) {
        this.connectionState = connectionState;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public boolean isPlayAgainVote() {
        return playAgainVote;
    }

    public void setPlayAgainVote(boolean playAgainVote) {
        this.playAgainVote = playAgainVote;
    }

    public boolean isEndGameVote() {
        return endGameVote;
    }

    public void setEndGameVote(boolean endGameVote) {
        this.endGameVote = endGameVote;
    }
}
