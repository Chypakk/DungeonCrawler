package org.chypakk;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.chypakk.utils.EnemyAI;
import org.chypakk.utils.FieldOfView;
import org.chypakk.utils.LevelGenerator;
import org.chypakk.utils.Render;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Game {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;
    private int levelDungeon = 1;
    private int visibleRadius = 4;

    private GameMap gameMap;
    private Player player;
    private List<Enemy> enemies;

    private final Screen screen;
    private final TextGraphics graphics;
    private final Render renderer;

    public Game() throws IOException {

        enemies = new ArrayList<>();
        screen = new TerminalScreen(new DefaultTerminalFactory().createTerminal());

        System.out.println("Screen size - " + screen.getTerminalSize().getRows() + ", " + screen.getTerminalSize().getColumns());
        graphics = screen.newTextGraphics();

        renderer = new Render(screen, graphics, WIDTH, HEIGHT);

        generateLevel();
    }

    public void start() throws IOException {
        screen.startScreen();

        while (true) {
            updatePlayerVisible();
            renderer.render(gameMap, player, enemies, levelDungeon);
//            draw();

            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.Escape) break;
            waitForPlayerInput(key);

            checkCombat();

            updateEnemies();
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

    private void generateLevel() {
        gameMap = new GameMap(WIDTH, HEIGHT);
        enemies = new ArrayList<>();
        LevelGenerator generator = new LevelGenerator(gameMap);

        generator.generate();
        player = generator.generatePlayer();
        generator.generateEnemies(enemies, player);

        screen.clear();

        updatePlayerVisible();
    }

    private void updatePlayerVisible() {
        gameMap.clearVisible();
        FieldOfView.calculatePlayerVisible(gameMap, player, visibleRadius);
    }

    private void updateEnemies() {
        EnemyAI.updateEnemies(enemies, player, gameMap);
    }


    private void draw() throws IOException {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {

                if (!gameMap.isExplored(x, y)) continue;

                if (gameMap.isVisible(x, y)) {

                    if (player.getX() == x && player.getY() == y) {
                        graphics.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
                        graphics.setCharacter(x, y, '@');
                    } else {
                        char tile = gameMap.getTile(x, y);
                        switch (tile) {
                            case '#':
                                graphics.setForegroundColor(TextColor.ANSI.CYAN);
                                graphics.setCharacter(x, y, '#');
                                break;

                            case '.':
                                graphics.setForegroundColor(TextColor.ANSI.DEFAULT);
                                graphics.setCharacter(x, y, '.');
                                break;

                            case '>':
                                graphics.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
                                graphics.setCharacter(x, y, '>');
                                break;
                        }
                    }
                } else {
                    graphics.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
                    graphics.setCharacter(x, y, gameMap.getTile(x, y));
                }

            }

        }

        for (Enemy enemy : enemies) {
            // Рисуем только видимых врагов
            if (gameMap.isVisible(enemy.getX(), enemy.getY())) {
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

    private void waitForPlayerInput(KeyStroke key) {
        if (key == null) return;
        Character input = key.getCharacter();

        if (input != null) {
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

                case 'z':
                case 'я':
                    return;
            }

            if (gameMap.getTile(newX, newY) != '#') {
                for (Enemy enemy : enemies) {
                    if (enemy.getX() == newX && enemy.getY() == newY) {
                        enemy.takeDamage(player.getAttackStrength());
                        System.out.println("Enemy take damage");
                    }
                }
                enemies.removeIf(Enemy::isDead);
                player.move(newX, newY);
            }

            if (gameMap.getTile(player.getX(), player.getY()) == '>') {
                levelDungeon++;
                generateLevel();
            }
        }
    }
}
