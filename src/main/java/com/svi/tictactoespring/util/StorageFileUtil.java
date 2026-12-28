package com.svi.tictactoespring.util;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.exceptions.RecordReadException;
import com.svi.tictactoespring.exceptions.RecordWriteException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public final class StorageFileUtil {
    private StorageFileUtil() {
    }

    public static List<String> readLines(Path file) {
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            return new ArrayList<>(lines);
        } catch (NoSuchFileException exception) {
            throw new RecordNotFoundException(ErrorMessage.RECORD_FILE_NOT_FOUND.formatted(file));
        } catch (IOException exception) {
            throw new RecordReadException(ErrorMessage.RECORD_READ_FAILED.formatted(file), exception);
        }
    }

    public static List<String> readValues(Path file) {
        List<String> lines = readLines(file);

        if (lines.size() != 1 || lines.getFirst().isEmpty()) {
            throw new RecordReadException(ErrorMessage.INVALID_RECORD_VALUES.formatted(file));
        }

        List<String> values = Arrays.asList(lines.getFirst().split(",", -1));

        return new ArrayList<>(values);
    }

    public static List<String> listIds(Path directory, String validationPattern) {
        Pattern pattern = Pattern.compile(validationPattern);

        try (var files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".txt"))
                    .map(name -> name.substring(0, name.length() - 4))
                    .filter(id -> pattern.matcher(id).matches())
                    .sorted()
                    .toList();
        } catch (IOException exception) {
            throw new RecordReadException(ErrorMessage.RECORDS_LIST_FAILED.formatted(directory), exception);
        }
    }

    public static void writeLines(Path file, List<String> lines) {
        try {
            Path temporary = Files.createTempFile(file.getParent(), ".textdb-", ".tmp");

            try {
                Files.write(temporary, lines, StandardCharsets.UTF_8);
                try {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException exception) {
            throw new RecordWriteException(ErrorMessage.RECORD_WRITE_FAILED.formatted(file), exception);
        }
    }
}
