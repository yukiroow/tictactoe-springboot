package com.svi.tictactoespring.repository.impl;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.config.StorageConfig;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.exceptions.RecordReadException;
import com.svi.tictactoespring.exceptions.RecordWriteException;
import com.svi.tictactoespring.model.Player;
import com.svi.tictactoespring.repository.PlayerRepository;
import com.svi.tictactoespring.util.StorageFileUtil;
import com.svi.tictactoespring.util.ValidationUtil;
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
            lobbies.forEach(ValidationUtil::validateLobbyCode);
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
        ValidationUtil.validateLobbyCode(lobbyCode);
        Path file = directory.resolve(playerId + ".txt");

        List<String> lobbies;
        try {
            lobbies = getPlayer(playerId).getLobbies();
        } catch (RecordNotFoundException exception) {
            lobbies = new ArrayList<>();
        }

        if (!lobbies.contains(lobbyCode)) {
            lobbies.add(lobbyCode);
            StorageFileUtil.writeLines(file, List.of(String.join(",", lobbies)));
        }
    }
}
