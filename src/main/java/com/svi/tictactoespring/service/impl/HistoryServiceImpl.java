package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.dto.response.GetLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetLobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.GetPlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetPlayersResponse;
import com.svi.tictactoespring.dto.response.GetRoundHistoryResponse;
import com.svi.tictactoespring.mapper.response.HistoryResponseMapper;
import com.svi.tictactoespring.model.Lobby;
import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.model.Player;
import com.svi.tictactoespring.repository.LobbyRepository;
import com.svi.tictactoespring.repository.PlayerRepository;
import com.svi.tictactoespring.repository.RoundRepository;
import com.svi.tictactoespring.service.HistoryService;
import com.svi.tictactoespring.util.PaginationUtil;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HistoryServiceImpl implements HistoryService {
    private final PlayerRepository playerRepository;
    private final LobbyRepository lobbyRepository;
    private final RoundRepository roundRepository;
    private final HistoryResponseMapper historyResponseMapper;

    public HistoryServiceImpl(PlayerRepository playerRepository, LobbyRepository lobbyRepository,
                              RoundRepository roundRepository, HistoryResponseMapper historyResponseMapper) {
        this.playerRepository = playerRepository;
        this.lobbyRepository = lobbyRepository;
        this.roundRepository = roundRepository;
        this.historyResponseMapper = historyResponseMapper;
    }

    @Override
    public GetPlayersResponse getPlayers(Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);
        List<String> players = playerRepository.getPlayers().stream()
                .filter(player -> !player.getLobbies().isEmpty())
                .map(Player::getPlayerId)
                .sorted()
                .toList();
        return historyResponseMapper.toPlayersResponse(players, page, limit);
    }

    @Override
    public GetPlayerLobbiesResponse getPlayerLobbies(String username, Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);
        Player player = playerRepository.getPlayer(ValidationUtil.normalizeUsername(username));
        return historyResponseMapper.toPlayerLobbiesResponse(player.getLobbies(), page, limit);
    }

    @Override
    public GetLobbiesResponse getLobbies(Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);
        List<String> lobbies = lobbyRepository.getLobbies().stream()
                .filter(lobby -> !lobby.getRounds().isEmpty())
                .map(Lobby::getLobbyCode)
                .sorted()
                .toList();
        return historyResponseMapper.toLobbiesResponse(lobbies, page, limit);
    }

    @Override
    public GetLobbyRoundsResponse getLobbyRounds(String lobbycode, Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);
        Lobby lobby = lobbyRepository.getLobby(ValidationUtil.validateLobbyCode(lobbycode));
        List<String> rounds = lobby.getRounds().stream().map(UUID::toString).toList();
        return historyResponseMapper.toLobbyRoundsResponse(rounds, page, limit);
    }

    @Override
    public GetRoundHistoryResponse getRound(String roundid, Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);
        UUID id = ValidationUtil.parseRoundId(roundid);
        List<Move> moves = roundRepository.getRound(id).getMoves();
        return historyResponseMapper.toRoundHistoryResponse(moves, page, limit);
    }

}
