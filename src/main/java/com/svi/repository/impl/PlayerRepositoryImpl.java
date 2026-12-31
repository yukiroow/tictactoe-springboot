package com.svi.repository.impl;

import com.svi.constant.ErrorMessage;
import com.svi.config.StorageConfig;
import com.svi.constant.ValidationPattern;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.exceptions.RecordReadException;
import com.svi.exceptions.RecordWriteException;
import com.svi.model.Player;
import com.svi.repository.PlayerRepository;
import com.svi.util.StorageFileUtil;
import com.svi.util.ValidationUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Repository
public class PlayerRepositoryImpl implements PlayerRepository {
    private final Path directory;

    public PlayerRepositoryImpl(StorageConfig storageConfig) {
        directory = storageConfig.getPlayersPath();
    }

    @Override
    public synchronized boolean createPlayerIfAbsent(String username) {
        String playerId = ValidationUtil.normalizeUsername(username);
        Path file = directory.resolve(playerId + ".txt");

        if (StorageFileUtil.listIds(directory, ValidationPattern.USERNAME).stream()
                .anyMatch(existingId -> existingId.equalsIgnoreCase(playerId))) {
            return false;
        }

        try {
            Files.createFile(file);
            return true;
        } catch (FileAlreadyExistsException exception) {
            return false;
        } catch (IOException | SecurityException exception) {
            throw new RecordWriteException(ErrorMessage.RECORD_WRITE_FAILED.getMessage().formatted(file), exception);
        }
    }

    @Override
    public synchronized Player getPlayer(String username) {
        String playerId = ValidationUtil.normalizeUsername(username);
        Path file = directory.resolve(playerId + ".txt");
        List<String> lines = StorageFileUtil.readLines(file);
        List<String> lobbies = lines.isEmpty() || (lines.size() == 1 && lines.getFirst().isEmpty())
                ? new ArrayList<>()
                : StorageFileUtil.readValues(file);

        try {
            lobbies = new ArrayList<>(lobbies.stream().map(ValidationUtil::normalizeLobbyCode).toList());
        } catch (IllegalArgumentException exception) {
            throw new RecordReadException(ErrorMessage.INVALID_PLAYER_RECORD.getMessage().formatted(playerId), exception);
        }

        if (new HashSet<>(lobbies).size() != lobbies.size()) {
            throw new RecordReadException(ErrorMessage.INVALID_PLAYER_RECORD.getMessage().formatted(playerId));
        }

        return new Player(playerId, lobbies);
    }

    @Override
    public synchronized List<Player> getPlayers() {
        return StorageFileUtil.listIds(directory, ValidationPattern.USERNAME).stream()
                .filter(id -> id.equals(ValidationUtil.normalizeUsername(id)))
                .map(this::getPlayer)
                .toList();
    }

    @Override
    public synchronized void savePlayerLobby(String username, String lobbyCode) {
        String playerId = ValidationUtil.normalizeUsername(username);
        String normalizedCode = ValidationUtil.normalizeLobbyCode(lobbyCode);
        Path file = directory.resolve(playerId + ".txt");

        List<String> lobbies;
        try {
            lobbies = getPlayer(playerId).getLobbies();
        } catch (RecordNotFoundException exception) {
            lobbies = new ArrayList<>();
        }

        if (!lobbies.contains(normalizedCode)) {
            lobbies.add(normalizedCode);
            StorageFileUtil.writeLines(file, List.of(String.join(",", lobbies)));
        }
    }
}
