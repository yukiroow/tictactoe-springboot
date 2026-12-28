package com.svi.tictactoespring.service;

import com.svi.tictactoespring.dto.response.LobbiesResponse;
import com.svi.tictactoespring.dto.response.LobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.PlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.PlayersResponse;
import com.svi.tictactoespring.dto.response.RoundHistoryResponse;

public interface HistoryService {
    PlayersResponse getPlayers(Integer page, Integer limit);

    PlayerLobbiesResponse getPlayerLobbies(String username, Integer page, Integer limit);

    LobbiesResponse getLobbies(Integer page, Integer limit);

    LobbyRoundsResponse getLobbyRounds(String lobbycode, Integer page, Integer limit);

    RoundHistoryResponse getRound(String roundid, Integer page, Integer limit);
}
