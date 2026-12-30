package com.svi.mapper;

import com.svi.dto.common.MoveSnapshot;
import com.svi.model.Move;
import org.springframework.stereotype.Component;

@Component
public class MoveSnapshotMapper {
    public MoveSnapshot toSnapshot(Move move) {
        return new MoveSnapshot(
                move.getPlayerId(),
                move.getSymbol(),
                move.getLocation(),
                move.getDateSave()
        );
    }
}
