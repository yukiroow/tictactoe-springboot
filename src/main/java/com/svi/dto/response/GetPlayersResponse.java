package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class GetPlayersResponse extends ApiResponse<List<String>> {
    public GetPlayersResponse() {
    }

    public GetPlayersResponse(List<String> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
