package com.svi.service;

import com.svi.dto.response.JoinLobbyResponse;
import com.svi.dto.response.LeaveLobbyResponse;
import com.svi.dto.websocket.state.LobbySnapshot;
import com.svi.enums.ReadySignal;
import com.svi.model.live.LiveLobby;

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
