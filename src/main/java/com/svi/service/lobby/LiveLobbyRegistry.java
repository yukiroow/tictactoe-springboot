package com.svi.service.lobby;

import com.svi.constant.ErrorMessage;
import com.svi.exceptions.RecordNotFoundException;
import com.svi.model.live.LiveLobby;
import com.svi.repository.LobbyRepository;
import com.svi.util.ValidationUtil;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LiveLobbyRegistry {
    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    private final LobbyRepository lobbyRepository;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, LiveLobby> liveLobbies = new ConcurrentHashMap<>();

    public LiveLobbyRegistry(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public synchronized boolean register(LiveLobby lobby) {
        if (isCodeInUse(lobby.getLobbyCode())) {
            return false;
        }
        return liveLobbies.putIfAbsent(lobby.getLobbyCode(), lobby) == null;
    }

    public String generateLobbyCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int index = 0; index < CODE_LENGTH; index++) {
            code.append(CODE_CHARACTERS.charAt(random.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }

    public Optional<LiveLobby> find(String lobbyCode) {
        if (lobbyCode == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(liveLobbies.get(ValidationUtil.normalizeLobbyCode(lobbyCode)));
    }

    public LiveLobby require(String lobbyCode) {
        String normalizedLobbyCode = ValidationUtil.normalizeLobbyCode(lobbyCode);
        return find(normalizedLobbyCode)
                .orElseThrow(() -> new RecordNotFoundException(
                        ErrorMessage.LOBBY_NOT_FOUND.getMessage().formatted(lobbyCode)));
    }

    public void remove(LiveLobby lobby) {
        liveLobbies.remove(lobby.getLobbyCode(), lobby);
    }

    private boolean isCodeInUse(String lobbyCode) {
        String normalizedCode = ValidationUtil.normalizeLobbyCode(lobbyCode);
        return liveLobbies.containsKey(normalizedCode)
                || lobbyRepository.getLobbyCodes().stream()
                .anyMatch(existingCode -> existingCode.equals(normalizedCode));
    }
}


