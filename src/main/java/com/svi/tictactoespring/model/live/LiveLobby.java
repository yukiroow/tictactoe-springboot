package com.svi.tictactoespring.model.live;

import com.svi.tictactoespring.enums.LobbyState;
import com.svi.tictactoespring.enums.PlayerRole;
import com.svi.tictactoespring.enums.PlayerSlot;

import java.util.HashMap;
import java.util.Map;

public class LiveLobby {
    private final String lobbyCode;
    private final LobbyMember creator;
    private LobbyMember secondPlayer;
    private final Map<String, LobbyMember> spectators = new HashMap<>();
    private LiveRound activeRound;
    private LobbyState state = LobbyState.WAITING;

    public LiveLobby(String lobbyCode, String creatorId) {
        this.lobbyCode = lobbyCode;
        this.creator = new LobbyMember(creatorId, PlayerRole.PLAYER, PlayerSlot.CREATOR);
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

}
