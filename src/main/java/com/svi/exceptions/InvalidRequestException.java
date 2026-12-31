package com.svi.exceptions;

import com.svi.constant.ErrorMessage;

public class InvalidRequestException extends IllegalArgumentException {
    private final ErrorMessage errorMessage;

    public InvalidRequestException(String message) {
        super(message);
        this.errorMessage = null;
    }

    public InvalidRequestException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
        this.errorMessage = errorMessage;
    }

    public ErrorMessage getErrorMessage() {
        return errorMessage;
    }
}
