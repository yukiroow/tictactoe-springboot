package com.svi.tictactoespring.repository;

import com.svi.tictactoespring.model.Player;

import java.util.List;

public interface PlayerRepository {
    boolean createPlayerIfAbsent(String username);

    Player getPlayer(String username);

    List<Player> getPlayers();

    void savePlayerLobby(String username, String lobbyCode);
}
