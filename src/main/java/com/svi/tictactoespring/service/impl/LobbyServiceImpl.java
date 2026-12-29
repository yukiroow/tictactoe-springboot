package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.model.live.LiveLobby;
import com.svi.tictactoespring.repository.LobbyRepository;
import com.svi.tictactoespring.service.LobbyService;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class LobbyServiceImpl implements LobbyService {
    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    private final LobbyRepository lobbyRepository;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, LiveLobby> liveLobbies = new ConcurrentHashMap<>();

    public LobbyServiceImpl(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    @Override
    public synchronized String createLobby(String creatorId) {
        String normalizedCreatorId = ValidationUtil.normalizeUsername(creatorId);
        while (true) {
            String lobbyCode = generateLobbyCode();
            if (isCodeInUse(lobbyCode)) {
                continue;
            }

            LiveLobby liveLobby = new LiveLobby(lobbyCode, normalizedCreatorId);
            if (liveLobbies.putIfAbsent(lobbyCode.toLowerCase(), liveLobby) == null) {
                return lobbyCode;
            }
        }
    }

    @Override
    public Optional<LiveLobby> findLiveLobby(String lobbyCode) {
        if (lobbyCode == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(liveLobbies.get(lobbyCode.toLowerCase()));
    }

    private boolean isCodeInUse(String lobbyCode) {
        String normalizedCode = lobbyCode.toLowerCase();
        return liveLobbies.containsKey(normalizedCode)
                || lobbyRepository.getLobbyCodes().stream()
                .anyMatch(existingCode -> existingCode.equalsIgnoreCase(lobbyCode));
    }

    private String generateLobbyCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int index = 0; index < CODE_LENGTH; index++) {
            code.append(CODE_CHARACTERS.charAt(random.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }
}
