package com.svi.service;

import com.svi.dto.response.GetLobbiesResponse;
import com.svi.dto.response.GetLobbyRoundsResponse;
import com.svi.dto.response.GetPlayerLobbiesResponse;
import com.svi.dto.response.GetPlayersResponse;
import com.svi.dto.response.GetRoundHistoryResponse;

public interface HistoryService {
    GetPlayersResponse getPlayers(Integer page, Integer limit);

    GetPlayerLobbiesResponse getPlayerLobbies(String username, Integer page, Integer limit);

    GetLobbiesResponse getLobbies(Integer page, Integer limit);

    GetLobbyRoundsResponse getLobbyRounds(String lobbycode, Integer page, Integer limit);

    GetRoundHistoryResponse getRound(String roundid, Integer page, Integer limit);
}
