package com.svi.service.impl;

import com.svi.repository.PlayerRepository;
import com.svi.service.PlayerService;
import org.springframework.stereotype.Service;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;

    public PlayerServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public boolean createPlayerIfAbsent(String username) {
        return playerRepository.createPlayerIfAbsent(username);
    }
}
