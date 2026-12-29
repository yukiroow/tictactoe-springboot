package com.svi.tictactoespring.controller.impl;

import com.svi.tictactoespring.controller.LobbyController;
import com.svi.tictactoespring.dto.request.CreateLobbyRequest;
import com.svi.tictactoespring.dto.response.CreateLobbyResponse;
import com.svi.tictactoespring.service.LobbyService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/game")
public class LobbyControllerImpl implements LobbyController {
    private final LobbyService liveLobbyService;

    public LobbyControllerImpl(LobbyService liveLobbyService) {
        this.liveLobbyService = liveLobbyService;
    }

    @Override
    @PostMapping(path = "/lobby", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateLobbyResponse> createLobby(@Valid @RequestBody CreateLobbyRequest request) {
        String lobbyCode = liveLobbyService.createLobby(request.getPlayerId());
        CreateLobbyResponse response = new CreateLobbyResponse(lobbyCode);

        return ResponseEntity.status(201).body(response);
    }
}
