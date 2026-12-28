package com.svi.tictactoespring.controller;

import com.svi.tictactoespring.dto.response.LobbiesResponse;
import com.svi.tictactoespring.dto.response.LobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.PlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.PlayersResponse;
import com.svi.tictactoespring.dto.response.RoundHistoryResponse;
import org.springframework.http.ResponseEntity;

public interface HistoryController {
    ResponseEntity<PlayersResponse> getPlayers(Integer page, Integer limit);

    ResponseEntity<PlayerLobbiesResponse> getPlayerLobbies(String username, Integer page, Integer limit);

    ResponseEntity<LobbiesResponse> getLobbies(Integer page, Integer limit);

    ResponseEntity<LobbyRoundsResponse> getLobbyRounds(String lobbycode, Integer page, Integer limit);

    ResponseEntity<RoundHistoryResponse> getRound(String roundid, Integer page, Integer limit);
}
