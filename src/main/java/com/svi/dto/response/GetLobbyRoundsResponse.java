package com.svi.dto.response;

import com.svi.dto.common.ApiResponse;

import java.util.List;

public class GetLobbyRoundsResponse extends ApiResponse<List<String>> {
    public GetLobbyRoundsResponse() {
    }

    public GetLobbyRoundsResponse(List<String> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
