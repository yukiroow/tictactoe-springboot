package com.svi.tictactoespring.repository;

import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.model.Round;

import java.util.List;
import java.util.UUID;

public interface RoundRepository {
    List<UUID> getRoundIds();

    Round getRound(UUID roundId);

    void saveMove(UUID roundId, Move move);
}
