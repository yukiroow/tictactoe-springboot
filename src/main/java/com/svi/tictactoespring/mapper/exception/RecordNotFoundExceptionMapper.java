package com.svi.tictactoespring.mapper.exception;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.ErrorResponse;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(1)
public class RecordNotFoundExceptionMapper {
    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<ErrorResponse> toResponse() {
        ErrorResponse response = new ErrorResponse(ErrorMessage.RECORD_NOT_FOUND.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}
