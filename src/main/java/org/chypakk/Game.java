package org.chypakk;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.chypakk.utils.LevelGenerator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;
    private int levelRoom = 1;
    private int visibleRadius = 4;

    private char[][] map;
    private boolean[][] visible;
    private boolean[][] explored;
    private List<Room> rooms;
    private List<Enemy> enemies;

    private final Screen screen;
    private final TextGraphics graphics;

    private GameMap gameMap;

    private Player player;

    public Game() throws IOException {
        rooms = new ArrayList<>();
        enemies = new ArrayList<>();
        screen = new TerminalScreen(new DefaultTerminalFactory().createTerminal());

        System.out.println("Screen size - " + screen.getTerminalSize().getRows() + ", " + screen.getTerminalSize().getColumns());
        graphics = screen.newTextGraphics();

        generateLevel();
    }

    public void start() throws IOException {
        screen.startScreen();

        while (true) {
            updateVisible();
            draw();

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

        updateVisible();
    }


    private void updateVisible() {

        gameMap.clearVisible();
        calculate(gameMap, player, visibleRadius);

//        for (int y = Math.max(0, player.getY() - visibleRadius - 1); y < Math.min(HEIGHT, player.getY() + visibleRadius + 1); y++) {
//            for (int x = Math.max(0, player.getX() - visibleRadius - 1); x < Math.min(WIDTH, player.getX() + visibleRadius + 1); x++) {
//                visible[y][x] = false;
//            }
//        }
//
//        for (int dy = -visibleRadius; dy < visibleRadius; dy++) {
//            for (int dx = -visibleRadius; dx < visibleRadius; dx++) {
//                int x = player.getX() + dx, y = player.getY() + dy;
//
//                if (x >= 0 && x <= WIDTH &&
//                        y >= 0 && y <= HEIGHT &&
//                        dx * dx + dy * dy <= visibleRadius * visibleRadius) {
//                    if (hasLineOfSight(player.getX(), player.getY(), x, y)) {
//                        visible[y][x] = true;
//                        explored[y][x] = true;
//                    }
//                }
//            }
//        }
    }

    private void calculate(GameMap map, Player player, int radius) {
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int x = player.getX() + dx;
                int y = player.getY() + dy;

                if (dx * dx + dy * dy <= radius * radius &&
                        map.isInBounds(x, y) &&
                        hasLineOfSight(map, player.getX(), player.getY(), x, y)) {
                    map.setVisible(x, y, true);
                }
            }
        }
    }

    private boolean hasLineOfSight(GameMap map, int xFrom, int yFrom, int xTo, int yTo) {
        int dx = Math.abs(xTo - xFrom);
        int dy = Math.abs(yTo - yFrom);
        int sx = xFrom < xTo ? 1 : -1;
        int sy = yFrom < yTo ? 1 : -1;
        int err = dx - dy;

        while (xFrom != xTo || yFrom != yTo) {
            if (map.getTile(xFrom, yFrom) == '#') return false;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                xFrom += sx;
            }
            if (e2 < dx) {
                err += dx;
                yFrom += sy;
            }
        }
        return true;
    }

    private void updateEnemies() {
        for (Enemy enemy : enemies) {
            if (hasLineOfSight(gameMap, enemy.getX(), enemy.getY(), player.getX(), player.getY())) {
                enemy.setAlert(true);
            }

            if (enemy.isAlert()) {
                moveToPlayer(enemy);
            } else {
                wanderRandomly(enemy);
            }
        }
    }

    private void moveToPlayer(Enemy enemy) {
        int dx = Integer.compare(player.getX(), enemy.getX());
        int dy = Integer.compare(player.getY(), enemy.getY());

        if (dx != 0 && isValidPosition(enemy.getX() + dx, enemy.getY())){
            enemy.setX(enemy.getX() + dx);
            enemy.setY(enemy.getY());
        } else if (dy != 0 && isValidPosition(enemy.getX(), enemy.getY() + dy)){
            enemy.setX(enemy.getX());
            enemy.setY(enemy.getY() + dy);
        }
    }

    private void wanderRandomly(Enemy enemy) {
        int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        List<int[]> possibleMoves = new ArrayList<>();

        for (int[] dir : directions) {
            int nearX = enemy.getX() + dir[0];
            int nearY = enemy.getY() + dir[1];

            if (isValidPosition(nearX, nearY)) {
                possibleMoves.add(dir);
            }
        }

        if (!possibleMoves.isEmpty()) {
            int[] move = possibleMoves.get(new Random().nextInt(possibleMoves.size()));

            enemy.setX(enemy.getX() + move[0]);
            enemy.setY(enemy.getY() + move[1]);
        }
    }

    private boolean isValidPosition(int x, int y) {
        return x >= 0 && x < WIDTH &&
                y >= 0 && y < HEIGHT &&
                gameMap.getTile(x, y) != '#' &&
                !isEnemyAt(x, y) &&
                !(player.getX() == x && player.getY() == y);
    }

    private boolean isEnemyAt(int x, int y) {
        for (Enemy e : enemies) {
            if (e.getX() == x && e.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private boolean hasLineOfSight(int xFrom, int yFrom, int xTo, int yTo) {
        int dx = Math.abs(xTo - xFrom);
        int dy = Math.abs(yTo - yFrom);
        int sx = xFrom < xTo ? 1 : -1;
        int sy = yFrom < yTo ? 1 : -1;
        int err = dx - dy;

        while (true) {
            // Если дошли до цели — видимость есть
            if (xFrom == xTo && yFrom == yTo) return true;

            // Если упёрлись в стену — видимости нет
            if (map[yFrom][xFrom] == '#') return false;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                xFrom += sx;
            }
            if (e2 < dx) {
                err += dx;
                yFrom += sy;
            }
        }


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
                    graphics.setCharacter(x, y, gameMap.getTile(x,y));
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
        graphics.putString(1, 0, "уровень - " + levelRoom);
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
            }

            if (gameMap.getTile(newX, newY) != '#') {
                for (Enemy enemy : enemies) {
                    if (enemy.getX() == newX && enemy.getY() == newY) {
                        enemy.takeDamage(player.getAttackStrength());
                        System.out.println("Enemy take damage");
                    }
                }
                enemies.removeAll(enemies.stream().filter(Enemy::isDead).toList());
                player.move(newX, newY);
            }

            if (gameMap.getTile(player.getX(), player.getY()) == '>') {
                levelRoom++;
                generateLevel();
            }
        }
    }
}
