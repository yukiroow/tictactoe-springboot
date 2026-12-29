package com.svi.tictactoespring.service.impl;

import com.svi.tictactoespring.repository.PlayerRepository;
import com.svi.tictactoespring.service.PlayerService;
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
