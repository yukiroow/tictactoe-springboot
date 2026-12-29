package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.response.GetLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetLobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.GetPlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetPlayersResponse;
import com.svi.tictactoespring.dto.response.GetRoundHistoryResponse;
import com.svi.tictactoespring.service.HistoryService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/history")
public class HistoryController {
    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping(path = "/players", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GetPlayersResponse> getPlayers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getPlayers(page, limit));
    }

    @GetMapping(path = "/players/{username}/lobbies", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GetPlayerLobbiesResponse> getPlayerLobbies(
            @PathVariable String username,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getPlayerLobbies(username, page, limit));
    }

    @GetMapping(path = "/lobbies", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GetLobbiesResponse> getLobbies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getLobbies(page, limit));
    }

    @GetMapping(path = "/lobbies/{lobbycode}/rounds", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GetLobbyRoundsResponse> getLobbyRounds(
            @PathVariable String lobbycode,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getLobbyRounds(lobbycode, page, limit));
    }

    @GetMapping(path = "/rounds/{roundid}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GetRoundHistoryResponse> getRound(
            @PathVariable String roundid,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getRound(roundid, page, limit));
    }
}
