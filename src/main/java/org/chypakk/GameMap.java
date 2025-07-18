package org.chypakk;

import org.chypakk.model.Cell;
import org.chypakk.model.Entity;
import org.chypakk.model.actors.Actor;
import org.chypakk.model.actors.Enemy;
import org.chypakk.model.actors.Player;
import org.chypakk.model.items.Item;

import java.util.ArrayList;
import java.util.List;

public class GameMap {
    private final int width;
    private final int height;

    private final Cell[][] cells;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;

        this.cells = new Cell[height][width];

        init();
    }

    private void init() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell(x, y, ' ', "empty");
            }
        }
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public Cell getCell(int x, int y) {
        if (isInBounds(x, y)) {
            return cells[y][x];
        }
        return null;
    }

    public char getTile(int x, int y) {
        return getCell(x, y).getTile();
    }

    public void setTile(int x, int y, char tile) {
        if (isInBounds(x, y)) {
            cells[y][x].setTile(tile);
        }
    }

    public boolean isVisible(int x, int y) {
        return getCell(x, y).isVisible();
    }

    public boolean isExplored(int x, int y) {
        return getCell(x, y).isExplored();
    }

    public void setVisible(int x, int y, boolean value) {
        if (isInBounds(x, y)) {
            getCell(x, y).setVisible(value);
        }
    }

    public boolean isWalkable(int x, int y) {
        return isInBounds(x, y) && getCell(x, y).isWalkable();
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public void clearVisible() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                getCell(x, y).setVisible(false);
            }
        }
    }

    public List<Item> getItems(){
        List<Item> items = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Entity currentEntity = getCell(x,y).getEntity();
                if (currentEntity instanceof Item) items.add((Item)currentEntity);
            }
        }
        return items;
    }

    public List<Enemy> getEnemies(){
        List<Enemy> items = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Entity currentEntity = getCell(x,y).getEntity();
                if (currentEntity instanceof Enemy) items.add((Enemy) currentEntity);
            }
        }
        return items;
    }

    public Player getPlayer(){
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Entity currentEntity = getCell(x,y).getEntity();
                if (currentEntity instanceof Player) return (Player) currentEntity;
            }
        }
        return null;
    }

    public void removeItem(Item item) {
        Cell cell = getCell(item.getX(), item.getY());
        cell.setEntity(null);
        item.setCell(null);
    }

    public void removeEnemy(Enemy enemy) {
        Cell cell = getCell(enemy.getX(), enemy.getY());
        cell.setEntity(null);
        enemy.setCell(null);
    }

    public void moveEnemy(Enemy enemy, Cell cell){
        Cell oldCell = getCell(enemy.getX(), enemy.getY());
        oldCell.setEntity(null);
        cell.setEntity(enemy);
        enemy.setCell(cell);

    }

    public void movePlayer(Player player, Cell cell) {
        Cell oldCell = getCell(player.getX(), player.getY());
        oldCell.setEntity(null);
        cell.setEntity(player);
        player.setCell(cell);
    }
}
