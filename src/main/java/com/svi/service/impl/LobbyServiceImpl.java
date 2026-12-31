package com.svi.service.impl;

import com.svi.dto.response.CreateLobbyResponse;
import com.svi.dto.response.JoinLobbyResponse;
import com.svi.dto.response.LeaveLobbyResponse;
import com.svi.dto.websocket.state.LobbySnapshot;
import com.svi.enums.ReadySignal;
import com.svi.model.live.LiveLobby;
import com.svi.service.LobbyService;
import com.svi.service.lobby.LobbyMemberService;
import com.svi.service.lobby.LobbyRoundService;
import com.svi.service.lobby.LiveLobbyRegistry;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LobbyServiceImpl implements LobbyService {
    private final LobbyMemberService lobbyMemberService;
    private final LobbyRoundService lobbyRoundService;
    private final LiveLobbyRegistry lobbyRegistry;

    public LobbyServiceImpl(
            LobbyMemberService lobbyMemberService,
            LobbyRoundService lobbyRoundService,
            LiveLobbyRegistry lobbyRegistry
    ) {
        this.lobbyMemberService = lobbyMemberService;
        this.lobbyRoundService = lobbyRoundService;
        this.lobbyRegistry = lobbyRegistry;
    }

    @Override
    public CreateLobbyResponse createLobby(String creatorId) {
        return lobbyMemberService.createLobby(creatorId);
    }

    @Override
    public JoinLobbyResponse joinLobby(String lobbyCode, String playerId) {
        return lobbyMemberService.joinLobby(lobbyCode, playerId);
    }

    @Override
    public LeaveLobbyResponse leaveLobby(String lobbyCode, String playerId) {
        return lobbyMemberService.leaveLobby(lobbyCode, playerId);
    }

    @Override
    public LobbySnapshot readyLobby(String lobbyCode, String playerId, ReadySignal readySignal) {
        return lobbyRoundService.readyLobby(lobbyCode, playerId, readySignal);
    }

    @Override
    public LobbySnapshot makeMove(String lobbyCode, String playerId, String roundId, int location) {
        return lobbyRoundService.makeMove(lobbyCode, playerId, roundId, location);
    }

    @Override
    public LobbySnapshot votePlayAgain(String lobbyCode, String playerId) {
        return lobbyRoundService.votePlayAgain(lobbyCode, playerId);
    }

    @Override
    public Optional<LiveLobby> findLiveLobby(String lobbyCode) {
        return lobbyRegistry.find(lobbyCode);
    }
}
