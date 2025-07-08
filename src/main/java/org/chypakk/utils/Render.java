package org.chypakk.utils;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import org.chypakk.model.actors.Enemy;
import org.chypakk.GameMap;
import org.chypakk.model.actors.Player;
import org.chypakk.model.items.Item;

import java.io.IOException;
import java.util.List;

public class Render {
    private final Screen screen;
    private final TextGraphics graphics;
    private final int width;
    private final int height;

    private RenderMode currentMode = RenderMode.GAME;

    public Render(Screen screen, TextGraphics graphics, int width, int height) {
        this.screen = screen;
        this.graphics = graphics;
        this.width = width;
        this.height = height;
    }

    public void render(GameMap map, Player player, List<Enemy> enemies, List<Item> items, int levelDungeon) throws IOException {
        if (currentMode == RenderMode.GAME){
            renderGame(map, player, enemies, items, levelDungeon);
        } else {
            renderInventory(player);
        }

    }

    private void renderGame(GameMap map, Player player, List<Enemy> enemies, List<Item> items, int levelDungeon) throws IOException {
        screen.clear();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                if (!map.isExplored(x, y)) continue;

                char tile = map.getTile(x, y);
                graphics.setForegroundColor(getTileColor(tile, map.isVisible(x, y)));
                graphics.setCharacter(x, y, tile);

            }
        }

        graphics.setForegroundColor(player.getColor());
        graphics.setCharacter(player.getX(), player.getY(), player.getSymbol());

        for (Enemy enemy : enemies) {
            if (map.isVisible(enemy.getX(), enemy.getY())) {
                graphics.setForegroundColor(enemy.getColor());
                graphics.setCharacter(enemy.getX(), enemy.getY(), enemy.getSymbol());
            }
        }

        for (Item item : items) {
            if (!map.isExplored(item.getX(), item.getY())) continue;

            if (map.isVisible(item.getX(), item.getY())) {
                graphics.setForegroundColor(item.getColor());
            } else {
                graphics.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
            }
            graphics.setCharacter(item.getX(), item.getY(), item.getSymbol());
        }

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(1, screen.getTerminalSize().getRows() - 1, "i - инвентарь, z - ждать");
        graphics.putString(1, 0, "уровень - " + levelDungeon);
        graphics.putString(1, 1, "HP - " + player.getHealth());

        screen.refresh();
    }

    public void renderInventory(Player player) throws IOException {
        screen.clear();

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(1, 1, "Инвентарь:");

        List<Item> inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            Item item = inventory.get(i);
            graphics.setForegroundColor(item.getColor());
            graphics.putString(3, 3 + i, (i+1) + ": " + item.getSymbol() + " " + item.getName());
        }

        screen.refresh();
    }

    private TextColor getTileColor(char tile, boolean isVisible) {
        if (isVisible) {
            return switch (tile) {
                case '#' -> TextColor.ANSI.CYAN;
                case '.' -> TextColor.ANSI.DEFAULT;
                case '>' -> TextColor.ANSI.YELLOW_BRIGHT;
                case '!' -> TextColor.ANSI.RED;
                default -> TextColor.ANSI.DEFAULT;
            };
        } else {
            return TextColor.ANSI.BLACK_BRIGHT;
        }
    }

    public void setGameMode() {
        currentMode = RenderMode.GAME;
    }

    public RenderMode getCurrentMode() {
        return currentMode;
    }

    public void setInventoryMode() {
        currentMode = RenderMode.INVENTORY;
    }
}
