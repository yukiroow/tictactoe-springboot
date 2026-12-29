package com.svi.tictactoespring.service;

import com.svi.tictactoespring.model.live.LiveLobby;

import java.util.Optional;

public interface LobbyService {
    String createLobby(String creatorId);

    Optional<LiveLobby> findLiveLobby(String lobbyCode);
}
