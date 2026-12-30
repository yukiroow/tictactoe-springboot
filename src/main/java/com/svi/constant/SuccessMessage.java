package com.svi.constant;

public enum SuccessMessage {
    RECORDS_FOUND("Records found.");

    private final String message;

    SuccessMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
