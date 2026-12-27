package com.svi.tictactoespring.exceptions;

public class RecordWriteException extends RuntimeException {
    public RecordWriteException(String message) {
        super(message);
    }

    public RecordWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}
