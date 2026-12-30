package com.svi.repository.impl;

import com.svi.config.StorageConfig;
import com.svi.model.Lobby;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LobbyRepositoryImplTest {
    @Test
    void getLobbyNormalizesCaseAndFindsLegacyMixedCaseFile(@TempDir Path temporaryDirectory) throws IOException {
        String previousInstanceRoot = System.getProperty("com.sun.aas.instanceRoot");
        System.setProperty("com.sun.aas.instanceRoot", temporaryDirectory.toString());
        try {
            StorageConfig storageConfig = new StorageConfig("data");
            UUID roundId = UUID.randomUUID();
            Files.writeString(storageConfig.getLobbiesPath().resolve("a1b2c3.txt"), roundId.toString());

            LobbyRepositoryImpl repository = new LobbyRepositoryImpl(storageConfig);
            Lobby lobby = repository.getLobby("A1B2C3");

            assertEquals("A1B2C3", lobby.getLobbyCode());
            assertEquals(List.of("A1B2C3"), repository.getLobbyCodes());
            assertEquals(List.of(roundId), lobby.getRounds());
        } finally {
            if (previousInstanceRoot == null) {
                System.clearProperty("com.sun.aas.instanceRoot");
            } else {
                System.setProperty("com.sun.aas.instanceRoot", previousInstanceRoot);
            }
        }
    }
}
