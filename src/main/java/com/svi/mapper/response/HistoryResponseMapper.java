package com.svi.mapper.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.common.MoveSnapshot;
import com.svi.dto.response.GetLobbiesResponse;
import com.svi.dto.response.GetLobbyRoundsResponse;
import com.svi.dto.response.GetPlayerLobbiesResponse;
import com.svi.dto.response.GetPlayersResponse;
import com.svi.dto.response.GetRoundHistoryResponse;
import com.svi.mapper.MoveSnapshotMapper;
import com.svi.model.Move;
import com.svi.util.PaginationUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HistoryResponseMapper {
    private final MoveSnapshotMapper moveSnapshotMapper;

    public HistoryResponseMapper(MoveSnapshotMapper moveSnapshotMapper) {
        this.moveSnapshotMapper = moveSnapshotMapper;
    }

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
        List<MoveSnapshot> snapshots = values.stream().map(moveSnapshotMapper::toSnapshot).toList();
        ApiResponse<List<MoveSnapshot>> paginated = PaginationUtil.paginate(snapshots, page, limit);
        return new GetRoundHistoryResponse(paginated.getList(), paginated.getMsg(), paginated.getPage(),
                paginated.getTotal());
    }
}
