package com.svi.tictactoespring.config;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.exceptions.RecordWriteException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class StorageConfig {
    private final Path rootPath;
    private final Path playersPath;
    private final Path lobbiesPath;
    private final Path roundsPath;

    public StorageConfig(@Value("${tictactoe.storage.root:textdb}") String storageRoot) {
        if (storageRoot.isBlank()) {
            throw new IllegalArgumentException(ErrorMessage.STORAGE_ROOT_REQUIRED.getMessage());
        }

        Path configuredRoot = Path.of(storageRoot);
        String instanceRoot = System.getProperty("com.sun.aas.instanceRoot", System.getProperty("user.dir"));
        rootPath = Path.of(instanceRoot).resolve(configuredRoot).toAbsolutePath().normalize();
        playersPath = rootPath.resolve("players");
        lobbiesPath = rootPath.resolve("lobbies");
        roundsPath = rootPath.resolve("rounds");

        try {
            Files.createDirectories(playersPath);
            Files.createDirectories(lobbiesPath);
            Files.createDirectories(roundsPath);
        } catch (IOException exception) {
            throw new RecordWriteException(ErrorMessage.STORAGE_INITIALIZATION_FAILED.getMessage(), exception);
        }
    }

    public Path getRootPath() {
        return rootPath;
    }

    public Path getPlayersPath() {
        return playersPath;
    }

    public Path getLobbiesPath() {
        return lobbiesPath;
    }

    public Path getRoundsPath() {
        return roundsPath;
    }
}
