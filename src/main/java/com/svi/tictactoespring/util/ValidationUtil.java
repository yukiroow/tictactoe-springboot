package com.svi.tictactoespring.util;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.exceptions.InvalidRequestException;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern USERNAME = Pattern.compile(ValidationPattern.USERNAME);
    private static final Pattern LOBBY_CODE = Pattern.compile(ValidationPattern.LOBBY_CODE);
    private static final Pattern ROUND_ID = Pattern.compile(ValidationPattern.UUID);

    private ValidationUtil() {
    }

    public static String normalizeUsername(String username) {
        if (username == null || !USERNAME.matcher(username).matches()) {
            throw new InvalidRequestException(ErrorMessage.INVALID_USERNAME.getMessage());
        }

        return username.toLowerCase();
    }

    public static String validateLobbyCode(String lobbyCode) {
        if (lobbyCode == null || !LOBBY_CODE.matcher(lobbyCode).matches()) {
            throw new InvalidRequestException(ErrorMessage.INVALID_LOBBY_CODE.getMessage());
        }

        return lobbyCode;
    }

    public static UUID parseRoundId(String roundId) {
        if (roundId == null || !ROUND_ID.matcher(roundId).matches()) {
            throw new InvalidRequestException(ErrorMessage.INVALID_ROUND_UUID.getMessage());
        }

        return UUID.fromString(roundId);
    }
}
