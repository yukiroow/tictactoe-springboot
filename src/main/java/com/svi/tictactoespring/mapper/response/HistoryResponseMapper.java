package com.svi.tictactoespring.mapper.response;

import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.dto.response.GetLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetLobbyRoundsResponse;
import com.svi.tictactoespring.dto.response.GetPlayerLobbiesResponse;
import com.svi.tictactoespring.dto.response.GetPlayersResponse;
import com.svi.tictactoespring.dto.response.GetRoundHistoryResponse;
import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.util.PaginationUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HistoryResponseMapper {
    public GetPlayersResponse toPlayersResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new GetPlayersResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(), paginated.getTotal());
    }

    public GetPlayerLobbiesResponse toPlayerLobbiesResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new GetPlayerLobbiesResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }

    public GetLobbiesResponse toLobbiesResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new GetLobbiesResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(), paginated.getTotal());
    }

    public GetLobbyRoundsResponse toLobbyRoundsResponse(List<String> values, Integer page, Integer limit) {
        ApiResponse<List<String>> paginated = PaginationUtil.paginate(values, page, limit);
        return new GetLobbyRoundsResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }

    public GetRoundHistoryResponse toRoundHistoryResponse(List<Move> values, Integer page, Integer limit) {
        ApiResponse<List<Move>> paginated = PaginationUtil.paginate(values, page, limit);
        return new GetRoundHistoryResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }
}
