package org.chypakk;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.AWTTerminalFontConfiguration;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;
import org.chypakk.model.actors.Enemy;
import org.chypakk.model.actors.Player;
import org.chypakk.model.items.Item;
import org.chypakk.utils.*;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Game {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;
    private int levelDungeon = 1;
    private boolean gameContinues;

    private GameMap gameMap;
    private Player player;
    private List<Enemy> enemies;
    private List<Item> items;

    private final Screen screen;
    private final Render renderer;

    public Game() throws IOException {

        enemies = new ArrayList<>();
        screen = new TerminalScreen(new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(WIDTH, HEIGHT))
                .setForceAWTOverSwing(true)
                .setTerminalEmulatorFontConfiguration(
                        SwingTerminalFontConfiguration.newInstance(new Font("Consolas", Font.PLAIN, 14))
                )
                .createTerminal());
        screen.setCursorPosition(null);
        renderer = new Render(screen, screen.newTextGraphics(), WIDTH, HEIGHT);
        gameContinues = true;

        System.out.println("Screen size - " + screen.getTerminalSize().getRows() + ", " + screen.getTerminalSize().getColumns());

        generateLevel(null);
    }

    public void start() throws IOException {
        screen.startScreen();

        while (gameContinues) {
            updatePlayerVisible();
            renderer.render(gameMap, player, enemies, items, levelDungeon);

            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.Escape) break;
            waitForPlayerInput(key);

            if (renderer.getCurrentMode() == RenderMode.GAME) {
                checkCombat();
                updateEnemies();
            }

            if (player.isDead()){
                renderer.setDeathMode();
            }

        }

        screen.stopScreen();
    }

    private void checkCombat() {
        for (Enemy enemy : enemies) {
            int distanceX = Math.abs(enemy.getX() - player.getX()), distanceY = Math.abs(enemy.getY() - player.getY());
            if (
                    (distanceX == 1 && distanceY == 0) || (distanceX == 0 && distanceY == 1)
            ) {
                player.takeDamage(enemy.getAttackStrength());
                System.out.println("Player get damage!");
            }
        }
    }

    private void generateLevel(Player player) {
        gameMap = new GameMap(WIDTH, HEIGHT);
        enemies = new ArrayList<>();
        items = new ArrayList<>();

        LevelGenerator generator = new LevelGenerator(gameMap);

        generator.generate();
        generator.generateItem(gameMap, items);

        if (player == null) this.player = generator.generatePlayer();
        else generator.placePlayer(player);

        generator.generateEnemies(enemies, this.player);

        screen.clear();

        updatePlayerVisible();
    }

    private void updatePlayerVisible() {
        gameMap.clearVisible();
        FieldOfView.calculatePlayerVisible(gameMap, player, player.getVisibleRadius());
    }

    private void updateEnemies() {
        EnemyAI.updateEnemies(enemies, player, gameMap);
    }

    private void waitForPlayerInput(KeyStroke key) throws IOException {
        if (key == null) return;
        Character input = key.getCharacter();

        if (input != null) {

            if (renderer.getCurrentMode() == RenderMode.INVENTORY) {
                handleInventoryInput(key);
                return;
            } else if (renderer.getCurrentMode() == RenderMode.DEATH){
                handleDeathInput(key);
                return;
            }

            int newX = player.getX(), newY = player.getY();

            switch (input) {
                case 'w':
                case 'ц':
                    newY--;
                    break;

                case 's':
                case 'ы':
                    newY++;
                    break;

                case 'a':
                case 'ф':
                    newX--;
                    break;

                case 'd':
                case 'в':
                    newX++;
                    break;

                case 'i':
                case 'ш':
                    renderer.setInventoryMode();
                    return;


                case 'z':
                case 'я':
                    return;
            }

            boolean canMove = true;
            if (gameMap.getTile(newX, newY) != '#') {
                for (Enemy enemy : enemies) {
                    if (enemy.getX() == newX && enemy.getY() == newY) {
                        enemy.takeDamage(player.getAttackStrength());
                        System.out.println("Enemy take damage");
                        canMove = false;
                        break;
                    }
                }
                enemies.removeIf(Enemy::isDead);
                for (Enemy enemy : enemies) {
                    if (enemy.getX() == newX && enemy.getY() == newY) {
                        canMove = false;
                        break;
                    }
                }

                Item item = findItemAt(newX, newY);
                if (item != null) {
                    player.addToInventory(item);
                    gameMap.setTile(newX, newY, '.');
                    items.remove(item);
                    System.out.println("Подобран: " + item.getName());
                }

                if (canMove) {
                    player.move(newX, newY);
                }
            }

            if (gameMap.getTile(player.getX(), player.getY()) == '>') {
                levelDungeon++;
                generateLevel(player);
            }
        }
    }

    private void handleDeathInput(KeyStroke key) {
        if (key.getCharacter() == 'y' || key.getCharacter() == 'н') {
            renderer.setGameMode();
            generateLevel(null);
        }
        else if (key.getCharacter() == 'n' || key.getCharacter() == 'т'){
            gameContinues = false;
        }
    }

    private void handleInventoryInput(KeyStroke key) throws IOException {
        if (key.getCharacter() == 'i' || key.getCharacter() == 'ш') {
            renderer.setGameMode();
            return;
        }

        if (key.getCharacter() != null) {

            char input = key.getCharacter();
            switch (input) {
                case 'w':
                case 'ц':
                    if (player.getSelectedItemIndex() > 0) {
                        player.setSelectedItemIndex(player.getSelectedItemIndex() - 1);
                    }
                    break;

                case 's':
                case 'ы':
                    if (player.getSelectedItemIndex() < player.getPageItems().size() - 1) {
                        player.setSelectedItemIndex(player.getSelectedItemIndex() + 1);
                    }
                    break;

                case 'a':
                case 'ф':
                    if (player.getInventoryPage() > 0) {
                        player.setInventoryPage(player.getInventoryPage() - 1);
                        player.setSelectedItemIndex(0);
                    }
                    break;

                case 'd':
                case 'в':
                    if (player.getInventoryPage() < player.getTotalPages() - 1) {
                        player.setInventoryPage(player.getInventoryPage() + 1);
                        player.setSelectedItemIndex(0);
                    }
                    break;

                case 'e':
                case 'у':
                    Item selectedItem = player.getSelectedItem();
                    if (selectedItem != null) {
                        player.useItem(selectedItem);
                    }

                    if (player.getPageItems().isEmpty() && player.getInventoryPage() > 0) {
                        player.setInventoryPage(player.getInventoryPage() - 1);
                    }
                    player.setSelectedItemIndex(Math.min(player.getSelectedItemIndex(), player.getPageItems().size() - 1));

                    break;
            }
            renderer.renderInventory(player);
        }
    }

    private Item findItemAt(int newX, int newY) {
        for (Item item : items) {
            if (item.getX() == newX && item.getY() == newY) return item;
        }
        return null;
    }
}
