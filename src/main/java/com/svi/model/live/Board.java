package com.svi.model.live;

import com.svi.enums.MoveSymbol;

public class Board {
    private final MoveSymbol[] cells = new MoveSymbol[9];

    public MoveSymbol getCell(int location) {
        return cells[location];
    }

    public void setCell(int location, MoveSymbol symbol) {
        cells[location] = symbol;
    }

    public MoveSymbol[] getCells() {
        return cells.clone();
    }
}
