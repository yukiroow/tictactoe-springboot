package com.svi.tictactoespring.mapper.exception;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.ErrorResponse;
import com.svi.tictactoespring.exceptions.InvalidRequestException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(1)
public class InvalidRequestExceptionMapper {
    @ExceptionHandler({InvalidRequestException.class, ConstraintViolationException.class})
    public ResponseEntity<ErrorResponse> toResponse() {
        ErrorResponse response = new ErrorResponse(ErrorMessage.RECORD_COULD_NOT_BE_SAVED.getMessage());

        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}
