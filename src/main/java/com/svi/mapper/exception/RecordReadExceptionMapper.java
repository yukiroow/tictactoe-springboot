package com.svi.mapper.exception;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.ErrorResponse;
import com.svi.exceptions.RecordReadException;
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
