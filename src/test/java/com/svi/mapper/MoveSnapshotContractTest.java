package com.svi.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.svi.dto.common.MoveSnapshot;
import com.svi.dto.websocket.event.MoveRecordedEvent;
import com.svi.enums.MoveSymbol;
import com.svi.enums.RoundState;
import com.svi.mapper.response.HistoryResponseMapper;
import com.svi.model.Move;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoveSnapshotContractTest {
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final MoveSnapshotMapper mapper = new MoveSnapshotMapper();

    @Test
    void moveSnapshotSerializesOnlyPublicMoveFields() {
        Move move = new Move("player1", MoveSymbol.X, 4, LocalDateTime.parse("2025-01-01T12:00:00"));

        JsonNode json = objectMapper.valueToTree(mapper.toSnapshot(move));

        assertEquals(Set.of("playerid", "symbol", "location", "datesave"), fieldNames(json));
    }

    @Test
    void moveRecordedEventEmbedsMoveSnapshotInsteadOfStoredMove() {
        MoveSnapshot move = mapper.toSnapshot(
                new Move("player1", MoveSymbol.X, 4, LocalDateTime.parse("2025-01-01T12:00:00"))
        );
        MoveRecordedEvent event = new MoveRecordedEvent(
                "ABC123", UUID.randomUUID(), move, new MoveSymbol[9], MoveSymbol.O, RoundState.ACTIVE
        );

        JsonNode json = objectMapper.valueToTree(event);

        assertEquals(Set.of("playerid", "symbol", "location", "datesave"), fieldNames(json.get("move")));
    }

    @Test
    void roundHistoryResponseSerializesOnlyPublicMoveFields() {
        Move move = new Move("player1", MoveSymbol.X, 4, LocalDateTime.parse("2025-01-01T12:00:00"));
        HistoryResponseMapper historyMapper = new HistoryResponseMapper(mapper);

        JsonNode json = objectMapper.valueToTree(historyMapper.toRoundHistoryResponse(List.of(move), 1, 10));

        assertEquals(Set.of("playerid", "symbol", "location", "datesave"), fieldNames(json.get("list").get(0)));
    }

    private Set<String> fieldNames(JsonNode json) {
        Set<String> fields = new HashSet<>();
        Iterator<String> names = json.fieldNames();
        names.forEachRemaining(fields::add);
        return fields;
    }
}
