package com.svi.tictactoespring.repository.impl;

import com.svi.tictactoespring.constant.ErrorMessage;
import com.svi.tictactoespring.config.StorageConfig;
import com.svi.tictactoespring.constant.DateTimeFormat;
import com.svi.tictactoespring.constant.ValidationPattern;
import com.svi.tictactoespring.enums.MoveSymbol;
import com.svi.tictactoespring.exceptions.RecordNotFoundException;
import com.svi.tictactoespring.exceptions.RecordReadException;
import com.svi.tictactoespring.exceptions.RecordWriteException;
import com.svi.tictactoespring.model.Move;
import com.svi.tictactoespring.model.Round;
import com.svi.tictactoespring.repository.RoundRepository;
import com.svi.tictactoespring.util.StorageFileUtil;
import com.svi.tictactoespring.util.ValidationUtil;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
public class RoundRepositoryImpl implements RoundRepository {
    private final Path directory;

    public RoundRepositoryImpl(StorageConfig storageConfig) {
        directory = storageConfig.getRoundsPath();
    }

    @Override
    public synchronized List<UUID> getRoundIds() {
        return StorageFileUtil.listIds(directory, ValidationPattern.UUID).stream()
                .filter(id -> id.equals(ValidationUtil.parseRoundId(id).toString()))
                .map(ValidationUtil::parseRoundId)
                .toList();
    }

    @Override
    public synchronized Round getRound(UUID roundId) {
        Objects.requireNonNull(roundId, ErrorMessage.ROUND_ID_REQUIRED.getMessage());
        Path file = directory.resolve(roundId + ".txt");
        List<String> lines = StorageFileUtil.readLines(file);

        if (lines.isEmpty()) {
            throw new RecordReadException(ErrorMessage.EMPTY_ROUND_RECORD.getMessage().formatted(roundId));
        }

        try {
            List<Move> moves = new ArrayList<>(lines.stream().map(this::parseMove).toList());
            Round round = new Round(roundId, moves);
            return round;
        } catch (RuntimeException exception) {
            throw new RecordReadException(ErrorMessage.INVALID_ROUND_RECORD.getMessage().formatted(roundId), exception);
        }
    }

    @Override
    public synchronized void saveMove(UUID roundId, Move move) {
        Objects.requireNonNull(roundId, ErrorMessage.ROUND_ID_REQUIRED.getMessage());
        Path file = directory.resolve(roundId + ".txt");

        List<Move> moves;
        List<String> lines;

        try {
            moves = getRound(roundId).getMoves();
        } catch (RecordNotFoundException exception) {
            moves = new ArrayList<>();
        }

        moves.add(move);

        try {
            lines = moves.stream().map(this::formatMove).toList();
        } catch (RuntimeException exception) {
            throw new RecordWriteException(ErrorMessage.INVALID_MOVE_RECORD.getMessage().formatted(roundId), exception);
        }

        StorageFileUtil.writeLines(file, lines);
    }

    private Move parseMove(String line) {
        String[] fields = line.split(",", -1);

        if (fields.length != 4 || !fields[2].matches("[0-8]")) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_MOVE_FIELDS.getMessage());
        }

        String playerId = ValidationUtil.normalizeUsername(fields[0]);

        if (!playerId.equals(fields[0])) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_STORED_USERNAME.getMessage());
        }

        Move move = new Move(playerId, MoveSymbol.valueOf(fields[1]), Integer.parseInt(fields[2]), DateTimeFormat.parse(fields[3]));
        return move;
    }

    private String formatMove(Move move) {
        if (move.getLocation() < 0 || move.getLocation() > 8) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_MOVE_LOCATION.getMessage());
        }

        return String.join(",", ValidationUtil.normalizeUsername(move.getPlayerId()),
                Objects.requireNonNull(move.getSymbol()).name(), Integer.toString(move.getLocation()),
                DateTimeFormat.format(move.getDateSave()));
    }
}
