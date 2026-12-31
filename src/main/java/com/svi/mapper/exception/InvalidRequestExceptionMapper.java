package com.svi.mapper.exception;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;
import com.svi.exceptions.InvalidRequestException;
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
    public ResponseEntity<ErrorResponse> toResponse(Exception exception) {
        String message = exception instanceof InvalidRequestException
                && (ErrorMessage.LOBBY_CREATOR_CANNOT_JOIN.getMessage().equals(exception.getMessage())
                || ErrorMessage.PLAYER_ALREADY_JOINED.getMessage().equals(exception.getMessage()))
                ? exception.getMessage()
                : ErrorMessage.RECORD_COULD_NOT_BE_SAVED.getMessage();
        ErrorResponse response = new ErrorResponse(message);

        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}
