package com.svi.tictactoespring.constant;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

public final class DateTimeFormat {
    public static final String PATTERN = "uuuu-MM-dd HH:mm:ss";

    private static final DateTimeFormatter RECORD_FORMATTER = DateTimeFormatter.ofPattern(PATTERN)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern DATE_SAVE = Pattern.compile(ValidationPattern.DATE_SAVE);

    private DateTimeFormat() {
    }

    public static LocalDateTime parse(String value) {
        if (value == null || !DATE_SAVE.matcher(value).matches()) {
            throw new DateTimeParseException(ErrorMessage.INVALID_MOVE_TIMESTAMP_FORMAT.getMessage(), value == null ? "" : value, 0);
        }

        LocalDateTime dateTime = LocalDateTime.parse(value, RECORD_FORMATTER);
        if (dateTime.getYear() < 1) {
            throw new DateTimeParseException(ErrorMessage.INVALID_MOVE_TIMESTAMP_YEAR.getMessage(), value, 0);
        }

        return dateTime;
    }

    public static String format(LocalDateTime dateTime) {
        if (dateTime == null || dateTime.getYear() < 1 || dateTime.getYear() > 9999) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_MOVE_TIMESTAMP.getMessage());
        }

        return RECORD_FORMATTER.format(dateTime);
    }
}
