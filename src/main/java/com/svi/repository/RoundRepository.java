package com.svi.repository;

import com.svi.model.Move;
import com.svi.model.Round;

import java.util.List;
import java.util.UUID;

public interface RoundRepository {
    List<UUID> getRoundIds();

    Round getRound(UUID roundId);

    void saveMove(UUID roundId, Move move);
}
