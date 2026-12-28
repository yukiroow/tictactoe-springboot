package com.svi.tictactoespring.dto.response;

import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.model.Move;

import java.util.List;

public class RoundHistoryResponse extends ApiResponse<List<Move>> {
    public RoundHistoryResponse() {
    }

    public RoundHistoryResponse(List<Move> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
