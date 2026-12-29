package com.svi.tictactoespring.repository.impl;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.config.StorageConfig;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.exceptions.RecordReadException;
import com.svi.tictactoespring.exceptions.RecordWriteException;
import com.svi.tictactoespring.model.Lobby;
import com.svi.tictactoespring.repository.LobbyRepository;
import com.svi.tictactoespring.util.StorageFileUtil;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.stereotype.Repository;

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
        return StorageFileUtil.listIds(directory, ValidationPattern.LOBBY_CODE);
    }

    @Override
    public synchronized Lobby getLobby(String lobbyCode) {
        ValidationUtil.validateLobbyCode(lobbyCode);

        if (!getLobbyCodes().contains(lobbyCode)) {
            throw new RecordNotFoundException(ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(lobbyCode));
        }

        List<String> values = StorageFileUtil.readValues(directory.resolve(lobbyCode + ".txt"));
        try {
            List<UUID> rounds = new ArrayList<>(values.stream().map(ValidationUtil::parseRoundId).toList());
            if (new HashSet<>(rounds).size() != rounds.size()) {
                throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD.getMessage().formatted(lobbyCode));
            }
            return new Lobby(lobbyCode, rounds);
        } catch (IllegalArgumentException exception) {
            throw new RecordReadException(ErrorMessage.INVALID_LOBBY_RECORD.getMessage().formatted(lobbyCode), exception);
        }
    }

    @Override
    public synchronized List<Lobby> getLobbies() {
        return getLobbyCodes().stream().map(this::getLobby).toList();
    }

    @Override
    public synchronized void saveLobbyRound(String lobbyCode, UUID roundId) {
        ValidationUtil.validateLobbyCode(lobbyCode);
        Objects.requireNonNull(roundId, ErrorMessage.ROUND_ID_REQUIRED.getMessage());
        Path file = directory.resolve(lobbyCode + ".txt");

        if (getLobbyCodes().stream().anyMatch(code -> code.equalsIgnoreCase(lobbyCode) && !code.equals(lobbyCode))) {
            throw new RecordWriteException(ErrorMessage.LOBBY_CODE_CONFLICT.getMessage().formatted(lobbyCode));
        }

        List<UUID> rounds;
        try {
            rounds = getLobby(lobbyCode).getRounds();
        } catch (RecordNotFoundException exception) {
            rounds = new ArrayList<>();
        }

        if (!rounds.contains(roundId)) {
            rounds.add(roundId);
            String associations = String.join(",", rounds.stream().map(UUID::toString).toList());
            StorageFileUtil.writeLines(file, List.of(associations));
        }
    }
}
