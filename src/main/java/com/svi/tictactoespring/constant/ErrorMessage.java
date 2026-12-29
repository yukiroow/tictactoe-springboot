package com.svi.tictactoespring.constant;

public final class ErrorMessage {
    public static final String RECORD_COULD_NOT_BE_SAVED = "Record could not be saved.";
    public static final String CORS_ORIGIN_NOT_ALLOWED = "Origin is not allowed.";
    public static final String RECORD_NOT_FOUND = "Record not found.";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Only application/json is supported.";
    public static final String UNEXPECTED_EXCEPTION = "The server ran into an unexpected exception.";
    public static final String INVALID_MOVE_TIMESTAMP_FORMAT = "Invalid move timestamp format.";
    public static final String INVALID_MOVE_TIMESTAMP_YEAR = "Invalid move timestamp year.";
    public static final String INVALID_MOVE_TIMESTAMP = "Invalid move timestamp.";
    public static final String INVALID_PAGINATION = "Page and limit must be at least 1.";
    public static final String STORAGE_ROOT_REQUIRED = "The textdb storage root is required.";
    public static final String STORAGE_INITIALIZATION_FAILED = "Could not initialize textdb.";
    public static final String INVALID_USERNAME = "Invalid username.";
    public static final String INVALID_LOBBY_CODE = "Invalid lobby code.";
    public static final String INVALID_ROUND_UUID = "Invalid round UUID.";
    public static final String RECORD_FILE_NOT_FOUND = "Record not found: %s";
    public static final String RECORD_READ_FAILED = "Could not read record: %s";
    public static final String INVALID_RECORD_VALUES = "Invalid comma-separated record: %s";
    public static final String RECORDS_LIST_FAILED = "Could not list records: %s";
    public static final String RECORD_WRITE_FAILED = "Could not write record: %s";
    public static final String LOBBY_NOT_FOUND = "Lobby not found: %s";
    public static final String PLAYER_NOT_IN_LOBBY = "Player is not a member of this lobby.";
    public static final String LOBBY_NOT_READY = "Lobby is not accepting readiness signals.";
    public static final String INVALID_READY_SIGNAL = "Invalid readiness signal.";
    public static final String ROUND_NOT_ACTIVE = "Round is not active.";
    public static final String STALE_ROUND = "Round is not the active round for this lobby.";
    public static final String NOT_PLAYER_TURN = "It is not this player's turn.";
    public static final String CELL_OCCUPIED = "The selected cell is already occupied.";
    public static final String ROUND_NOT_ENDED = "A rematch vote is only accepted after the round ends.";
    public static final String INVALID_LOBBY_RECORD = "Invalid lobby record: %s";
    public static final String ROUND_ID_REQUIRED = "Round ID is required.";
    public static final String LOBBY_CODE_CONFLICT = "Lobby code conflicts with an existing record: %s";
    public static final String PAYARA_STOMP_REGISTRATION_FAILED = "Could not register the Payara STOMP endpoint";
    public static final String INVALID_PLAYER_RECORD = "Invalid player record: %s";
    public static final String EMPTY_ROUND_RECORD = "Empty round record: %s";
    public static final String INVALID_ROUND_RECORD = "Invalid round record: %s";
    public static final String INVALID_MOVE_RECORD = "Invalid move record: %s";
    public static final String INVALID_MOVE_FIELDS = "Invalid move fields.";
    public static final String INVALID_STORED_USERNAME = "Invalid stored username.";
    public static final String INVALID_MOVE_LOCATION = "Invalid move location.";

    private ErrorMessage() {
    }
}
