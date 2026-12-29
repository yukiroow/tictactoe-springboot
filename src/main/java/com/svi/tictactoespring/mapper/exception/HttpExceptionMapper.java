package com.svi.tictactoespring.mapper.exception;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.dto.response.ErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class HttpExceptionMapper extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers,
                                                          HttpStatusCode statusCode, WebRequest request) {
        String message = switch (statusCode.value()) {
            case 400 -> ErrorMessage.RECORD_COULD_NOT_BE_SAVED.getMessage();
            case 403 -> ErrorMessage.CORS_ORIGIN_NOT_ALLOWED.getMessage();
            case 404 -> ErrorMessage.RECORD_NOT_FOUND.getMessage();
            case 406, 415 -> ErrorMessage.UNSUPPORTED_MEDIA_TYPE.getMessage();
            default -> statusCode.is5xxServerError()
                    ? ErrorMessage.UNEXPECTED_EXCEPTION.getMessage()
                    : HttpStatus.valueOf(statusCode.value()).getReasonPhrase();
        };

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);

        ErrorResponse error = new ErrorResponse(message);

        return new ResponseEntity<>(error, responseHeaders, statusCode);
    }

}
