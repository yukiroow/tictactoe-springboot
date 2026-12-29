package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.model.Move;

import java.util.List;

public class GetRoundHistoryResponse extends ApiResponse<List<Move>> {
    public GetRoundHistoryResponse() {
    }

    public GetRoundHistoryResponse(List<Move> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
