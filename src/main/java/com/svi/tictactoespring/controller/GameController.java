package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.request.CreateLobbyRequest;
import com.svi.tictactoespring.dto.request.CreatePlayerRequest;
import com.svi.tictactoespring.dto.response.CreateLobbyResponse;
import com.svi.tictactoespring.service.LobbyService;
import com.svi.tictactoespring.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/game")
public class GameController {
    private final LobbyService liveLobbyService;
    private final PlayerService playerService;

    public GameController(LobbyService liveLobbyService, PlayerService playerService) {
        this.liveLobbyService = liveLobbyService;
        this.playerService = playerService;
    }

    @PostMapping(path = "/lobby", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateLobbyResponse> createLobby(@Valid @RequestBody CreateLobbyRequest request) {
        String lobbyCode = liveLobbyService.createLobby(request.getPlayerId());
        CreateLobbyResponse response = new CreateLobbyResponse(lobbyCode);

        return ResponseEntity.status(201).body(response);
    }

    @PostMapping(path = "/player", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> createPlayer(@Valid @RequestBody CreatePlayerRequest request) {
        boolean created = playerService.createPlayerIfAbsent(request.getUsername());
        return ResponseEntity.status(created ? 201 : 200).build();
    }
}
