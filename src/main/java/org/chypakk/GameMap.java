package org.chypakk;

import java.util.Arrays;

public class GameMap {
    private final int width;
    private final int height;

    private final char[][] tiles;
    private final boolean[][] visible;
    private final boolean[][] explored;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;

        tiles = new char[height][width];
        visible = new boolean[height][width];
        explored = new boolean[height][width];

        init();
    }

    private void init(){
        for (int y = 0; y < height; y++) {
            Arrays.fill(tiles[y], ' ');
            Arrays.fill(visible[y], false);
            Arrays.fill(explored[y], false);
        }
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public char getTile(int x, int y){
        return tiles[y][x];
    }

    public void setTile(int x, int y, char tile){
        if (isInBounds(x, y)){
            tiles[y][x] = tile;
        }
    }

    public boolean isVisible(int x, int y){
        return visible[y][x];
    }

    public boolean isExplored(int x, int y){
        return explored[y][x];
    }

    public void setVisible(int x, int y, boolean value){
        if (isInBounds(x, y)){
            visible[y][x] = value;
            if (value) explored[y][x] = true;
        }
    }

    public boolean isWalkable(int x, int y) {
        return isInBounds(x, y) && tiles[y][x] != '#';
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public void clearVisible(){
        for (boolean[] row : visible){
            Arrays.fill(row, false);
        }
    }
}
