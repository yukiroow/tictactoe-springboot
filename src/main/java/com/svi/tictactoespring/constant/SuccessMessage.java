package com.svi.tictactoespring.constant;

public enum SuccessMessage {
    HEALTH_OK("OK"),
    RECORDS_FOUND("Records found.");

    private final String message;

    SuccessMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
