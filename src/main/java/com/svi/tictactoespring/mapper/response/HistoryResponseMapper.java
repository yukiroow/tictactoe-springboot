package com.svi.tictactoespring.mapper.response;

import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.dto.response.LobbiesResponse;
import com.svi.tictactoespring.dto.response.LobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.PlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.PlayersResponse;
import com.svi.tictactoespring.dto.response.RoundHistoryResponse;
import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.util.PaginationUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HistoryResponseMapper {
    public PlayersResponse toPlayersResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new PlayersResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(), paginated.getTotal());
    }

    public PlayerLobbiesResponse toPlayerLobbiesResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new PlayerLobbiesResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }

    public LobbiesResponse toLobbiesResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new LobbiesResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(), paginated.getTotal());
    }

    public LobbyRoundsResponse toLobbyRoundsResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new LobbyRoundsResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }

    public RoundHistoryResponse toRoundHistoryResponse(List<Move> values, Integer page, Integer limit) {
        ApiResponse<List<Move>> paginated = PaginationUtil.paginate(values, page, limit);
        return new RoundHistoryResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }
}
