package com.svi.repository.impl;

import com.svi.constant.ErrorMessage;
import com.svi.config.StorageConfig;
import com.svi.constant.ValidationPattern;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Lobby;
import com.svi.repository.LobbyRepository;
import com.svi.util.StorageFileUtil;
import com.svi.util.ValidationUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
public class LobbyRepositoryImpl implements LobbyRepository {
    private final Path directory;

    public LobbyRepositoryImpl(StorageConfig storageConfig) {
        directory = storageConfig.getLobbiesPath();
    }

    @Override
    public synchronized List<String> getLobbyCodes() {
        return StorageFileUtil.listIds(directory, ValidationPattern.LOBBY_CODE).stream()
                .map(ValidationUtil::normalizeLobbyCode)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public synchronized Lobby getLobby(String lobbyCode) {
        String normalizedCode = ValidationUtil.normalizeLobbyCode(lobbyCode);
        String storedCode = findStoredCode(normalizedCode);
        List<String> values = StorageFileUtil.readValues(directory.resolve(storedCode + ".txt"));

        try {
            List<UUID> rounds = new ArrayList<>(values.stream().map(ValidationUtil::parseRoundId).toList());
            if (new HashSet<>(rounds).size() != rounds.size()) {
                throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD.getMessage().formatted(normalizedCode));
            }
            return new Lobby(normalizedCode, rounds);
        } catch (IllegalArgumentException exception) {
            throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD.getMessage().formatted(normalizedCode), exception);
        }
    }

    @Override
    public synchronized List<Lobby> getLobbies() {
        return getLobbyCodes().stream().map(this::getLobby).toList();
    }

    @Override
    public synchronized void saveLobbyRound(String lobbyCode, UUID roundId) {
        String normalizedCode = ValidationUtil.normalizeLobbyCode(lobbyCode);
        Objects.requireNonNull(roundId, ErrorMessage.ROUND_ID_REQUIRED.getMessage());
        Path file = directory.resolve(normalizedCode + ".txt");

        List<String> storedCodes = StorageFileUtil.listIds(directory, ValidationPattern.LOBBY_CODE).stream()
                .filter(code -> code.equalsIgnoreCase(normalizedCode))
                .toList();
        if (storedCodes.size() > 1) {
            throw new RecordWriteException(ErrorMessage.LOBBY_CODE_CONFLICT.getMessage().formatted(normalizedCode));
        }

        List<UUID> rounds;
        try {
            rounds = getLobby(normalizedCode).getRounds();
        } catch (RecordNotFoundException exception) {
            rounds = new ArrayList<>();
        }

        if (!rounds.contains(roundId)) {
            rounds.add(roundId);
            String associations = String.join(",", rounds.stream().map(UUID::toString).toList());
            StorageFileUtil.writeLines(file, List.of(associations));
            Path storedFile = storedCodes.isEmpty()
                    ? file
                    : directory.resolve(storedCodes.getFirst() + ".txt");
            boolean sameFile = false;
            if (!storedCodes.isEmpty()) {
                try {
                    sameFile = Files.isSameFile(file, storedFile);
                } catch (IOException exception) {
                    throw new RecordWriteException(
                            ErrorMessage.RECORD_WRITE_FAILED.getMessage().formatted(storedFile), exception
                    );
                }
            }
            if (!storedCodes.isEmpty() && !storedCodes.getFirst().equals(normalizedCode)
                    && !sameFile) {
                try {
                    Files.delete(storedFile);
                } catch (IOException exception) {
                    throw new RecordWriteException(
                            ErrorMessage.RECORD_WRITE_FAILED.getMessage().formatted(directory.resolve(storedCodes.getFirst() + ".txt")),
                            exception
                    );
                }
            }
        }
    }

    private String findStoredCode(String normalizedCode) {
        List<String> storedCodes = StorageFileUtil.listIds(directory, ValidationPattern.LOBBY_CODE).stream()
                .filter(code -> code.equalsIgnoreCase(normalizedCode))
                .toList();
        if (storedCodes.isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(normalizedCode));
        }
        if (storedCodes.size() > 1) {
            throw new RecordReadException(ErrorMessage.LOBBY_CODE_CONFLICT.getMessage().formatted(normalizedCode));
        }
        return storedCodes.getFirst();
    }
}
