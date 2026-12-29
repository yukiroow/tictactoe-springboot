package com.svi.tictactoespring.service;

import com.svi.tictactoespring.dto.response.JoinLobbyResponse;
import com.svi.tictactoespring.dto.response.LeaveLobbyResponse;
import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.enums.ReadySignal;
import com.svi.tictactoespring.model.live.LiveLobby;

import java.util.Optional;

public interface LobbyService {
    String createLobby(String creatorId);

    JoinLobbyResponse joinLobby(String lobbyCode, String playerId);

    LeaveLobbyResponse leaveLobby(String lobbyCode, String playerId);

    LobbySnapshot readyLobby(String lobbyCode, String playerId, ReadySignal readySignal);

    LobbySnapshot makeMove(String lobbyCode, String playerId, String roundId, int location);

    LobbySnapshot votePlayAgain(String lobbyCode, String playerId);

    LobbySnapshot voteEndLobby(String lobbyCode, String playerId);

    Optional<LiveLobby> findLiveLobby(String lobbyCode);
}
