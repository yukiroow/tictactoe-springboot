package com.svi.repository;

import com.svi.model.Lobby;

import java.util.List;
import java.util.UUID;

public interface LobbyRepository {
    List<String> getLobbyCodes();

    Lobby getLobby(String lobbyCode);

    List<Lobby> getLobbies();

    void saveLobbyRound(String lobbyCode, UUID roundId);
}
