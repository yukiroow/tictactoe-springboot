package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class GetLobbiesResponse extends ApiResponse<List<String>> {
    public GetLobbiesResponse() {
    }

    public GetLobbiesResponse(List<String> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
