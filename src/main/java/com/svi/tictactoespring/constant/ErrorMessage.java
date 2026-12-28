package com.svi.tictactoespring.constant;

public final class ErrorMessage {
    public static final String RECORD_COULD_NOT_BE_SAVED = "Record could not be saved.";
    public static final String CORS_ORIGIN_NOT_ALLOWED = "Origin is not allowed.";
    public static final String RECORD_NOT_FOUND = "Record not found.";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Only application/json is supported.";
    public static final String UNEXPECTED_EXCEPTION = "The server ran into an unexpected exception.";

    private ErrorMessage() {
    }
}
