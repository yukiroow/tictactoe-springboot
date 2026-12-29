package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.request.CreateLobbyRequest;
import com.svi.tictactoespring.dto.response.CreateLobbyResponse;
import org.springframework.http.ResponseEntity;

public interface LobbyController {
    ResponseEntity<CreateLobbyResponse> createLobby(CreateLobbyRequest request);
}
