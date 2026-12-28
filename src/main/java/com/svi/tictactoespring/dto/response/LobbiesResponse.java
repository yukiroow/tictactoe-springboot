package com.svi.tictactoespring.dto.response;

import com.svi.tictactoespring.dto.common.ApiResponse;

import java.util.List;

public class LobbiesResponse extends ApiResponse<List<String>> {
    public LobbiesResponse() {
    }

    public LobbiesResponse(List<String> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
