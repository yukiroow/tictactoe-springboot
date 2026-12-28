package com.svi.tictactoespring.dto.response;

import com.svi.tictactoespring.dto.common.ApiResponse;

import java.util.List;

public class PlayerLobbiesResponse extends ApiResponse<List<String>> {
    public PlayerLobbiesResponse() {
    }

    public PlayerLobbiesResponse(List<String> list, String msg, int page, int total) {
        super(list, msg, page, total);
    }
}
