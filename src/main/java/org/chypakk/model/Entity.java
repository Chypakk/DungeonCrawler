package org.chypakk.model;

import com.googlecode.lanterna.TextColor;

public abstract class Entity {
    protected Cell currentCell;
    private char symbol;
    private TextColor color;

    public TextColor getColor() {
        return color;
    }

    public void setColor(TextColor color) {
        this.color = color;
    }

    public char getSymbol() {
        return symbol;
    }

    protected void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public int getX() {
        return currentCell.getX();
    }

    public int getY() {
        return currentCell.getY();
    }

    public void setCell(Cell currentCell) {
        this.currentCell = currentCell;
    }

}
