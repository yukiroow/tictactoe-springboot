package com.svi.tictactoespring.util;

import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.exceptions.InvalidRequestException;

import java.util.ArrayList;
import java.util.List;

public final class Pagination {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_LIMIT = 10;

    private Pagination() {
    }

    public static <T> ApiResponse<List<T>> paginate(List<T> items, Integer page, Integer limit) {
        int requestedPage = page == null ? DEFAULT_PAGE : page;
        int requestedLimit = limit == null ? DEFAULT_LIMIT : limit;

        if (requestedPage < 1 || requestedLimit < 1) {
            throw new InvalidRequestException("Page and limit must be at least 1.");
        }

        int total = items.size();
        long from = (long) (requestedPage - 1) * requestedLimit;

        if (from >= total) {
            return new ApiResponse<>(new ArrayList<>(), "Records found.", requestedPage, total);
        }

        long to = Math.min(from + requestedLimit, total);
        List<T> result = new ArrayList<>(items.subList((int) from, (int) to));
        return new ApiResponse<>(result, "Records found.", requestedPage, total);
    }
}
