package com.svi.tictactoespring.mapper.exception;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.ErrorResponse;
import com.svi.tictactoespring.exceptions.RecordReadException;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(0)
public class RecordReadExceptionMapper {
    @ExceptionHandler(RecordReadException.class)
    public ResponseEntity<ErrorResponse> toResponse(RecordReadException exception) {
        ErrorResponse response = new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION.getMessage());

        return ResponseEntity.internalServerError()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}
