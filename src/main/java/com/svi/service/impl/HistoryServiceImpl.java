package com.svi.service.impl;

import com.svi.dto.response.GetLobbiesResponse;
import com.svi.dto.response.GetLobbyRoundsResponse;
import com.svi.dto.response.GetPlayerLobbiesResponse;
import com.svi.dto.response.GetPlayersResponse;
import com.svi.dto.response.GetRoundHistoryResponse;
import com.svi.mapper.response.HistoryResponseMapper;
import com.svi.model.Lobby;
import com.svi.model.Move;
import com.svi.model.Player;
import com.svi.repository.LobbyRepository;
import com.svi.repository.PlayerRepository;
import com.svi.repository.RoundRepository;
import com.svi.service.HistoryService;
import com.svi.util.PaginationUtil;
import com.svi.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.util.Comparator;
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

        String normalizedUsername = ValidationUtil.normalizeUsername(username);
        Player player = playerRepository.getPlayer(normalizedUsername);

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

        String normalizedCode = ValidationUtil.normalizeLobbyCode(lobbycode);
        Lobby lobby = lobbyRepository.getLobby(normalizedCode);
        List<String> rounds = lobby.getRounds().stream().map(UUID::toString).toList();

        return historyResponseMapper.toLobbyRoundsResponse(rounds, page, limit);
    }

    @Override
    public GetRoundHistoryResponse getRound(String roundid, Integer page, Integer limit) {
        PaginationUtil.validate(page, limit);

        UUID id = ValidationUtil.parseRoundId(roundid);
        List<Move> moves = roundRepository.getRound(id).getMoves().stream()
                .sorted(Comparator.comparing(Move::getDateSave))
                .toList();

        return historyResponseMapper.toRoundHistoryResponse(moves, page, limit);
    }

}
