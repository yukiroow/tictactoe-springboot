package com.svi.tictactoespring.util;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.constant.SuccessMessage;
import com.svi.tictactoespring.dto.common.ApiResponse;
import com.svi.tictactoespring.exceptions.InvalidRequestException;

import java.util.ArrayList;
import java.util.List;

public final class PaginationUtil {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_LIMIT = 10;

    private PaginationUtil() {
    }

    public static <T> ApiResponse<List<T>> paginate(List<T> items, Integer page, Integer limit) {
        validate(page, limit);
        int requestedPage = page == null ? DEFAULT_PAGE : page;
        int requestedLimit = limit == null ? DEFAULT_LIMIT : limit;

        int total = items.size();
        long from = (long) (requestedPage - 1) * requestedLimit;

        if (from >= total) {
            List<T> emptyPage = new ArrayList<>();
            ApiResponse<List<T>> response = new ApiResponse<>(emptyPage, SuccessMessage.RECORDS_FOUND.getMessage(), requestedPage, total);
            return response;
        }

        long to = Math.min(from + requestedLimit, total);
        List<T> result = new ArrayList<>(items.subList((int) from, (int) to));
        ApiResponse<List<T>> response = new ApiResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage(), requestedPage, total);
        return response;
    }

    public static void validate(Integer page, Integer limit) {
        if ((page != null && page < 1) || (limit != null && limit < 1)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_PAGINATION.getMessage());
        }
    }
}
