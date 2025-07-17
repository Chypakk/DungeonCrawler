package org.chypakk.model;

public class Cell {
    private final int x;
    private final int y;

    private char tile;

    private Entity entity;

    private boolean visible;
    private boolean explored;

    public Cell(int x, int y, char tile) {
        this.x = x;
        this.y = y;
        this.tile = tile;
        this.visible = false;
        this.explored = false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public char getTile() {
        return tile;
    }

    public void setTile(char tile) {
        this.tile = tile;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
        if (entity != null) entity.setCell(this);
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (visible) explored = true;
    }

    public boolean isExplored() {
        return explored;
    }

    public boolean isWalkable() {
        return tile != '#' && tile != '>' && entity == null;
    }
}
