package com.svi.tictactoespring.dto.response;

import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.model.Move;

import java.util.List;

public class GetRoundHistoryResponse extends ApiResponse<List<Move>> {
    public GetRoundHistoryResponse() {
    }

    public GetRoundHistoryResponse(List<Move> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
