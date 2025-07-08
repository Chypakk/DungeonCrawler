package org.chypakk.utils;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import org.chypakk.Enemy;
import org.chypakk.GameMap;
import org.chypakk.Player;
import org.w3c.dom.Text;

import java.io.IOException;
import java.util.List;

public class Render {
    private final Screen screen;
    private final TextGraphics graphics;
    private final int width;
    private final int height;

    public Render(Screen screen, TextGraphics graphics, int width, int height) {
        this.screen = screen;
        this.graphics = graphics;
        this.width = width;
        this.height = height;
    }

    public void render(GameMap map, Player player, List<Enemy> enemies, int levelDungeon) throws IOException {
        screen.clear();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                if (!map.isExplored(x, y)) continue;

                char tile = map.getTile(x, y);
                graphics.setForegroundColor(getTileColor(tile, map.isVisible(x,y)));
                graphics.setCharacter(x, y, tile);

            }
        }

        graphics.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
        graphics.setCharacter(player.getX(), player.getY(), '@');

        for (Enemy enemy : enemies) {
            // Рисуем только видимых врагов
            if (map.isVisible(enemy.getX(), enemy.getY())) {
                graphics.setForegroundColor(TextColor.ANSI.RED);
                graphics.setCharacter(enemy.getX(), enemy.getY(), 'E');
            }
        }

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(1, screen.getTerminalSize().getRows() - 1, "i - инвентарь");
        graphics.putString(1, 0, "уровень - " + levelDungeon);
        graphics.putString(1, 1, "HP - " + player.getHealth());

        screen.refresh();
    }

    private TextColor getTileColor(char tile, boolean isVisible) {
        if (isVisible) {
            return switch (tile) {
                case '#' -> TextColor.ANSI.CYAN;
                case '.' -> TextColor.ANSI.DEFAULT;
                case '>' -> TextColor.ANSI.YELLOW_BRIGHT;
                default -> TextColor.ANSI.DEFAULT;
            };
        } else {
            return TextColor.ANSI.BLACK_BRIGHT;
        }
    }
}
