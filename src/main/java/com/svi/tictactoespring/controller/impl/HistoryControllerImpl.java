package com.svi.tictactoespring.controller.impl;

import com.svi.tictactoespring.controller.HistoryController;
import com.svi.tictactoespring.dto.response.LobbiesResponse;
import com.svi.tictactoespring.dto.response.LobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.PlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.PlayersResponse;
import com.svi.tictactoespring.dto.response.RoundHistoryResponse;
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
public class HistoryControllerImpl implements HistoryController {
    private final HistoryService historyService;

    public HistoryControllerImpl(HistoryService historyService) {
        this.historyService = historyService;
    }

    @Override
    @GetMapping(path = "/players", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PlayersResponse> getPlayers(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getPlayers(page, limit));
    }

    @Override
    @GetMapping(path = "/players/{username}/lobbies", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PlayerLobbiesResponse> getPlayerLobbies(
            @PathVariable String username,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getPlayerLobbies(username, page, limit));
    }

    @Override
    @GetMapping(path = "/lobbies", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbiesResponse> getLobbies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getLobbies(page, limit));
    }

    @Override
    @GetMapping(path = "/lobbies/{lobbycode}/rounds", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LobbyRoundsResponse> getLobbyRounds(
            @PathVariable String lobbycode,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getLobbyRounds(lobbycode, page, limit));
    }

    @Override
    @GetMapping(path = "/rounds/{roundid}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RoundHistoryResponse> getRound(
            @PathVariable String roundid,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(historyService.getRound(roundid, page, limit));
    }
}
