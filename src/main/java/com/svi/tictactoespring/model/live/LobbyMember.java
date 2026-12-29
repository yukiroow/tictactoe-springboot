package com.svi.tictactoespring.model.live;

import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;

public class LobbyMember {
    private final String playerId;
    private final PlayerRole role;
    private final PlayerSlot slot;
    private boolean ready;
    private boolean playAgainVote;
    private boolean endGameVote;

    public LobbyMember(String playerId, PlayerRole role, PlayerSlot slot) {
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
