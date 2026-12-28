package com.svi.tictactoespring.constant;

public final class ValidationPattern {
    public static final String USERNAME = "(?i)(?!(?:con|prn|aux|nul|com[1-9]|lpt[1-9])$)[a-z0-9_-]{1,64}";
    public static final String LOBBY_CODE = "[A-Za-z0-9]{6}";
    public static final String UUID = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
    public static final String DATE_SAVE = "[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}";

    private ValidationPattern() {
    }
}
