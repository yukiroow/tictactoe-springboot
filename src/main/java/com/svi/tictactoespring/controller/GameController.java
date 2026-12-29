package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.request.CreateLobbyRequest;
import com.svi.tictactoespring.dto.request.CreatePlayerRequest;
import com.svi.tictactoespring.dto.request.JoinLobbyRequest;
import com.svi.tictactoespring.dto.request.LeaveLobbyRequest;
import com.svi.tictactoespring.dto.request.MoveLobbyRequest;
import com.svi.tictactoespring.dto.request.LobbyVoteRequest;
import com.svi.tictactoespring.dto.request.ReadyLobbyRequest;
import com.svi.tictactoespring.dto.response.CreateLobbyResponse;
import com.svi.tictactoespring.dto.response.JoinLobbyResponse;
import com.svi.tictactoespring.dto.response.LeaveLobbyResponse;
import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.service.LobbyService;
import com.svi.tictactoespring.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @PostMapping(path = "/lobby/{lobbycode}/join", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JoinLobbyResponse> joinLobby(
            @PathVariable String lobbycode,
            @Valid @RequestBody JoinLobbyRequest request
    ) {
        JoinLobbyResponse response = liveLobbyService.joinLobby(lobbycode, request.getPlayerId());
        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/lobby/{lobbycode}/leave", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LeaveLobbyResponse> leaveLobby(
            @PathVariable String lobbycode,
            @Valid @RequestBody LeaveLobbyRequest request
    ) {
        LeaveLobbyResponse response = liveLobbyService.leaveLobby(lobbycode, request.getPlayerId());
        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/lobby/{lobbycode}/ready", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbySnapshot> readyLobby(
            @PathVariable String lobbycode,
            @Valid @RequestBody ReadyLobbyRequest request
    ) {
        LobbySnapshot response = liveLobbyService.readyLobby(
                lobbycode,
                request.getPlayerId(),
                request.getType()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/lobby/{lobbycode}/move", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbySnapshot> makeMove(
            @PathVariable String lobbycode,
            @Valid @RequestBody MoveLobbyRequest request
    ) {
        LobbySnapshot response = liveLobbyService.makeMove(
                lobbycode,
                request.getPlayerId(),
                request.getRoundId(),
                request.getLocation()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/lobby/{lobbycode}/play-again", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbySnapshot> votePlayAgain(
            @PathVariable String lobbycode,
            @Valid @RequestBody LobbyVoteRequest request
    ) {
        LobbySnapshot response = liveLobbyService.votePlayAgain(lobbycode, request.getPlayerId());
        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/lobby/{lobbycode}/end", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbySnapshot> voteEndLobby(
            @PathVariable String lobbycode,
            @Valid @RequestBody LobbyVoteRequest request
    ) {
        LobbySnapshot response = liveLobbyService.voteEndLobby(lobbycode, request.getPlayerId());
        return ResponseEntity.ok(response);
    }

}
