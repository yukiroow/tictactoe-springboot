package com.svi.util;

import com.svi.constant.ErrorMessage;
import com.svi.enums.LobbyState;
import com.svi.enums.MoveSymbol;
import com.svi.enums.PlayerRole;
import com.svi.enums.RoundState;
import com.svi.exceptions.InvalidRequestException;
import com.svi.model.live.LiveLobby;
import com.svi.model.live.LiveRound;
import com.svi.model.live.LobbyMember;

import java.util.UUID;

public class GameUtil {
    public static boolean hasWinningLine(MoveSymbol[] cells, MoveSymbol symbol) {
        int[][] lines = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };
        for (int[] line : lines) {
            if (cells[line[0]] == symbol && cells[line[1]] == symbol && cells[line[2]] == symbol) {
                return true;
            }
        }
        return false;
    }


    public static LiveRound requireActiveRound(LiveLobby lobby, UUID requestedRoundId) {
        LiveRound round = lobby.getActiveRound();

        if (round == null || !round.getRoundId().equals(requestedRoundId)) {
            throw new InvalidRequestException(ErrorMessage.STALE_ROUND.getMessage());
        }
        if (lobby.getState() != LobbyState.PLAYING || round.getState() != RoundState.ACTIVE) {
            throw new InvalidRequestException(ErrorMessage.ROUND_NOT_ACTIVE.getMessage());
        }

        return round;
    }

    public static void requireValidMoveContext(int location, MoveSymbol symbol, LiveRound round) {
        if (location < 0 || location > 8) {
            throw new InvalidRequestException(ErrorMessage.INVALID_MOVE_LOCATION.getMessage());
        }
        if (symbol == null) {
            throw new InvalidRequestException(ErrorMessage.PLAYER_NOT_IN_LOBBY.getMessage());
        }
        if (symbol != round.getTurn()) {
            throw new InvalidRequestException(ErrorMessage.NOT_PLAYER_TURN.getMessage());
        }
        if (round.getBoard().getCell(location) != null) {
            throw new InvalidRequestException(ErrorMessage.CELL_OCCUPIED.getMessage());
        }
    }
}
