package org.chypakk.ui;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import org.chypakk.model.Cell;
import org.chypakk.model.Entity;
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
        switch (currentMode) {
            case RenderMode.GAME -> renderGame(map, player, enemies, items, levelDungeon);
            case RenderMode.INVENTORY -> renderInventory(player);
            case RenderMode.DEATH -> renderDeathScreen();
        }
    }

    public void renderDeathScreen() throws IOException {
        screen.clear();

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(width / 2 - 33, height / 2 - 8, "██╗   ██╗ ██████╗ ██╗   ██╗    ██████╗ ██╗██████╗ ███████╗██████╗");
        graphics.putString(width / 2 - 33, height / 2 - 7, "╚██╗ ██╔╝██╔═══██╗██║   ██║    ██╔══██╗██║██╔══██╗██╔════╝██╔══██╗");
        graphics.putString(width / 2 - 33, height / 2 - 6, " ╚████╔╝ ██║   ██║██║   ██║    ██║  ██║██║██║  ██║█████╗  ██║  ██║");
        graphics.putString(width / 2 - 33, height / 2 - 5, "  ╚██╔╝  ██║   ██║██║   ██║    ██║  ██║██║██║  ██║██╔══╝  ██║  ██║");
        graphics.putString(width / 2 - 33, height / 2 - 4, "  ╚██╔╝  ██║   ██║██║   ██║    ██║  ██║██║██║  ██║██╔══╝  ██║  ██║");
        graphics.putString(width / 2 - 33, height / 2 - 3, "   ██║   ╚██████╔╝╚██████╔╝    ██████╔╝██║██████╔╝███████╗██████╔╝");
        graphics.putString(width / 2 - 33, height / 2 - 2, "   ╚═╝    ╚═════╝  ╚═════╝     ╚═════╝ ╚═╝╚═════╝ ╚══════╝╚═════╝");
        graphics.putString(width / 2 - 10, height / 2, "Начать заново? [y/n]");

        screen.refresh();
    }

    private void renderGame(GameMap map, Player player, List<Enemy> enemies, List<Item> items, int levelDungeon) throws IOException {
        screen.clear();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = map.getCell(x, y);
                if (!cell.isExplored()) continue;

                Entity entity = cell.getEntity();
                char symbol;
                TextColor color;
                
                if (entity == null){
                    symbol = cell.getTile();
                    color = getTileColor(symbol, cell.isVisible());
                } else if (cell.isVisible()) {
                    symbol = entity.getSymbol();
                    color = entity.getColor();
                } else if (entity instanceof Item) {
                    symbol = entity.getSymbol();
                    color = TextColor.ANSI.BLACK_BRIGHT;
                } else {
                    symbol = cell.getTile();
                    color = getTileColor(symbol, false);
                }

                graphics.setForegroundColor(color);
                graphics.setCharacter(x, y, symbol);

//                if (cell.getEntity() != null) {
//                    if (entity instanceof Enemy) {
//                        if (cell.isVisible()) {
//                            graphics.setForegroundColor(entity.getColor());
//                            graphics.setCharacter(x, y, entity.getSymbol());
//                        }
//                        else {
//                            char tile = cell.getTile();
//                            graphics.setForegroundColor(getTileColor(tile, cell.isVisible()));
//                            graphics.setCharacter(x, y, tile);
//                        }
//                    } else if (entity instanceof Item) {
//
//                        if (cell.isVisible()) {
//                            graphics.setForegroundColor(entity.getColor());
//                        } else {
//                            graphics.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
//                        }
//                        graphics.setCharacter(x, y, entity.getSymbol());
//                    }
//
//                } else {
//                    char tile = cell.getTile();
//                    graphics.setForegroundColor(getTileColor(tile, cell.isVisible()));
//                    graphics.setCharacter(x, y, tile);
//                }

            }
        }

        graphics.setForegroundColor(player.getColor());
        graphics.setCharacter(player.getX(), player.getY(), player.getSymbol());

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(1, screen.getTerminalSize().getRows() - 1, "i - инвентарь, z - ждать");
        graphics.putString(1, 0, "уровень - " + levelDungeon);
        graphics.putString(1, 1, "HP - " + player.getHealth() + "/" + player.getMaxHealth());

        screen.refresh();
    }

    public void renderInventory(Player player) throws IOException {
        screen.clear();

        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        StringBuilder title = new StringBuilder("Инвентарь:");
        int totalPages = player.getTotalPages();
        if (totalPages > 1) {
            title.append("[Страница \"");
            title.append(player.getInventoryPage() + 1);
            title.append("\" из \"");
            title.append(totalPages);
            title.append("\"]");
        }
        graphics.putString(1, 1, title.toString());

        List<Item> pageItems = player.getPageItems();

        for (int i = 0; i < pageItems.size(); i++) {
            Item item = pageItems.get(i);

            TextColor bg = TextColor.ANSI.BLACK;
            TextColor fg = TextColor.ANSI.WHITE;
            String prefix = "  ";

            if (i == player.getSelectedItemIndex()) {
                bg = TextColor.ANSI.WHITE;
                fg = TextColor.ANSI.BLACK;
                prefix = "> ";
            }

            graphics.setBackgroundColor(bg);
            graphics.setForegroundColor(fg);
            graphics.putString(3, 3 + i, prefix + item.getSymbol() + " " + item.getName());

        }

        renderDescriptionItem(player);
        renderStatusPlayer(player);

        graphics.putString(1, 1, "");

        screen.refresh();
    }

    private void renderDescriptionItem(Player player) {
        if (player.getSelectedItem() != null) {
            graphics.setBackgroundColor(TextColor.ANSI.BLACK);
            graphics.setForegroundColor(TextColor.ANSI.WHITE);
            graphics.putString(3, height / 2 + 8, player.getSelectedItem().getDescription());
        }
        graphics.setBackgroundColor(TextColor.ANSI.BLACK);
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

    private void renderStatusPlayer(Player player) {
        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(width / 2 + 10, 1, "HP - " + player.getHealth() + "/" + player.getMaxHealth());
        graphics.setBackgroundColor(TextColor.ANSI.BLACK);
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

    public void setDeathMode() {
        currentMode = RenderMode.DEATH;
    }
}
