package com.svi.util;

import com.svi.constant.ErrorMessage;
import com.svi.constant.ValidationPattern;
import com.svi.enums.PlayerRole;
import com.svi.exceptions.InvalidRequestException;
import com.svi.model.live.LiveLobby;
import com.svi.model.live.LobbyMember;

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

    public static String normalizeLobbyCode(String lobbyCode) {
        if (lobbyCode == null || !LOBBY_CODE.matcher(lobbyCode).matches()) {
            throw new InvalidRequestException(ErrorMessage.INVALID_LOBBY_CODE.getMessage());
        }

        return lobbyCode.toUpperCase(Locale.ROOT);
    }

    public static UUID parseRoundId(String roundId) {
        if (roundId == null || !ROUND_ID.matcher(roundId).matches()) {
            throw new InvalidRequestException(ErrorMessage.INVALID_ROUND_UUID.getMessage());
        }

        return UUID.fromString(roundId);
    }

}
