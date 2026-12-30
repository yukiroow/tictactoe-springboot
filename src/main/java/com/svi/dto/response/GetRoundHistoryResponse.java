package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;
import com.svi.dto.common.MoveSnapshot;

import java.util.List;

public class GetRoundHistoryResponse extends ApiResponse<List<MoveSnapshot>> {
    public GetRoundHistoryResponse() {
    }

    public GetRoundHistoryResponse(List<MoveSnapshot> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
