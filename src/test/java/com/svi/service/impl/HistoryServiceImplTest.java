package com.svi.service.impl;

import com.svi.dto.common.MoveSnapshot;
import com.svi.mapper.MoveSnapshotMapper;
import com.svi.mapper.response.HistoryResponseMapper;
import com.svi.model.Move;
import com.svi.model.Round;
import com.svi.repository.RoundRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.svi.enums.MoveSymbol.O;
import static com.svi.enums.MoveSymbol.X;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HistoryServiceImplTest {
    @Test
    void getRoundReturnsMovesInAscendingDateSaveOrderAndKeepsTieOrder() {
        UUID roundId = UUID.randomUUID();
        LocalDateTime earlier = LocalDateTime.parse("2025-01-01T12:00:00");
        LocalDateTime later = earlier.plusSeconds(1);
        Move laterMove = new Move("player3", X, 4, later);
        Move firstMoveAtTie = new Move("player1", X, 0, earlier);
        Move secondMoveAtTie = new Move("player2", O, 3, earlier);
        RoundRepository roundRepository = new RoundRepository() {
            @Override
            public List<UUID> getRoundIds() {
                return List.of(roundId);
            }

            @Override
            public Round getRound(UUID requestedRoundId) {
                return new Round(requestedRoundId, List.of(
                        laterMove,
                        firstMoveAtTie,
                        secondMoveAtTie
                ));
            }

            @Override
            public void saveMove(UUID requestedRoundId, Move move) {
                throw new UnsupportedOperationException();
            }
        };
        HistoryServiceImpl historyService = new HistoryServiceImpl(
                null,
                null,
                roundRepository,
                new HistoryResponseMapper(new MoveSnapshotMapper())
        );

        List<MoveSnapshot> moves = historyService.getRound(roundId.toString(), 1, 10).getList();

        assertEquals(List.of("player1", "player2", "player3"),
                moves.stream().map(MoveSnapshot::getPlayerId).toList());
    }
}
