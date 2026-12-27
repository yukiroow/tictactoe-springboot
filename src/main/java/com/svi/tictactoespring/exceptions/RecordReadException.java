package com.svi.tictactoespring.exceptions;

public class RecordReadException extends RuntimeException {
    public RecordReadException(String message) {
        super(message);
    }

    public RecordReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
