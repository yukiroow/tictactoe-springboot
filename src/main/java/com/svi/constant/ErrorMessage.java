package com.svi.constant;

public enum ErrorMessage {
    RECORD_COULD_NOT_BE_SAVED("Record could not be saved."),
    CORS_ORIGIN_NOT_ALLOWED("Origin is not allowed."),
    RECORD_NOT_FOUND("Record not found."),
    UNSUPPORTED_MEDIA_TYPE("Only application/json is supported."),
    UNEXPECTED_EXCEPTION("The server ran into an unexpected exception."),
    INVALID_MOVE_TIMESTAMP_FORMAT("Invalid move timestamp format."),
    INVALID_MOVE_TIMESTAMP_YEAR("Invalid move timestamp year."),
    INVALID_MOVE_TIMESTAMP("Invalid move timestamp."),
    INVALID_PAGINATION("Page and limit must be at least 1."),
    STORAGE_ROOT_REQUIRED("The textdb storage root is required."),
    STORAGE_INITIALIZATION_FAILED("Could not initialize textdb."),
    INVALID_USERNAME("Invalid username."),
    INVALID_LOBBY_CODE("Invalid lobby code."),
    INVALID_ROUND_UUID("Invalid round UUID."),
    RECORD_FILE_NOT_FOUND("Record not found: %s"),
    RECORD_READ_FAILED("Could not read record: %s"),
    INVALID_RECORD_VALUES("Invalid comma-separated record: %s"),
    RECORDS_LIST_FAILED("Could not list records: %s"),
    RECORD_WRITE_FAILED("Could not write record: %s"),
    LOBBY_NOT_FOUND("Lobby not found: %s"),
    PLAYER_NOT_IN_LOBBY("Player is not a member of this lobby."),
    LOBBY_CREATOR_CANNOT_JOIN("The lobby creator cannot join their own lobby."),
    PLAYER_ALREADY_JOINED("Player has already joined this lobby."),
    LOBBY_NOT_READY("Lobby is not accepting readiness signals."),
    INVALID_READY_SIGNAL("Invalid readiness signal."),
    ROUND_NOT_ACTIVE("Round is not active."),
    STALE_ROUND("Round is not the active round for this lobby."),
    NOT_PLAYER_TURN("It is not this player's turn."),
    CELL_OCCUPIED("The selected cell is already occupied."),
    ROUND_NOT_ENDED("A rematch vote is only accepted after the round ends."),
    INVALID_LOBBY_RECORD("Invalid lobby record: %s"),
    ROUND_ID_REQUIRED("Round ID is required."),
    LOBBY_CODE_CONFLICT("Lobby code conflicts with an existing record: %s"),
    PAYARA_STOMP_REGISTRATION_FAILED("Could not register the Payara STOMP endpoint"),
    INVALID_PLAYER_RECORD("Invalid player record: %s"),
    EMPTY_ROUND_RECORD("Empty round record: %s"),
    INVALID_ROUND_RECORD("Invalid round record: %s"),
    INVALID_MOVE_RECORD("Invalid move record: %s"),
    INVALID_MOVE_FIELDS("Invalid move fields."),
    INVALID_STORED_USERNAME("Invalid stored username."),
    INVALID_MOVE_LOCATION("Invalid move location.");

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
