package com.svi.mapper.exception;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class UnexpectedExceptionMapper {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> toResponse(Exception exception) {
        ErrorResponse response = new ErrorResponse(ErrorMessage.UNEXPECTED_EXCEPTION.getMessage());

        return ResponseEntity.internalServerError()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}
