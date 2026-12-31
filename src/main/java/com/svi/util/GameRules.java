package com.svi.util;

import com.svi.enums.MoveSymbol;

public final class GameRules {
    private static final int[][] WINNING_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private GameRules() {
    }

    public static boolean hasWinningLine(MoveSymbol[] cells, MoveSymbol symbol) {
        for (int[] line : WINNING_LINES) {
            if (cells[line[0]] == symbol && cells[line[1]] == symbol && cells[line[2]] == symbol) {
                return true;
            }
        }
        return false;
    }
}

