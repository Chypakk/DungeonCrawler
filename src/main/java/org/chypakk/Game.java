package org.chypakk;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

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

    private final Screen screen;
    private final TextGraphics graphics;

    private Player player;

    public Game() throws IOException {
        rooms = new ArrayList<>();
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
        }

        screen.stopScreen();
    }

    private void generateLevel() {
        screen.clear();

        map = new char[HEIGHT][WIDTH];
        visible = new boolean[HEIGHT][WIDTH];
        explored = new boolean[HEIGHT][WIDTH];
        rooms = new ArrayList<>();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                map[y][x] = ' ';
                visible[y][x] = false;
                explored[y][x] = false;
            }
        }

        generateRooms();
        generatePlayer();
        updateVisible();
    }

    private void updateVisible() {

        for (int y = Math.max(0, player.getY() - visibleRadius - 1); y < Math.min(HEIGHT, player.getY()  + visibleRadius + 1); y++) {
            for (int x = Math.max(0, player.getX() - visibleRadius - 1); x < Math.min(WIDTH, player.getX() + visibleRadius + 1); x++) {
                visible[y][x] = false;
            }
        }

        for (int dy = -visibleRadius; dy < visibleRadius; dy++) {
            for (int dx = -visibleRadius; dx < visibleRadius; dx++) {
                int x = player.getX() + dx, y = player.getY() + dy;

                if (x >= 0 && x <= WIDTH &&
                        y >= 0 && y <= HEIGHT &&
                        dx * dx + dy * dy <= visibleRadius * visibleRadius){
                    if (hasLineOfSight(player.getX(), player.getY(), x, y)){
                        visible[y][x] = true;
                        explored[y][x] = true;
                    }
                }
            }
        }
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
            if (e2 > -dy) { err -= dy; xFrom += sx; }
            if (e2 < dx)  { err += dx; yFrom += sy; }
        }
    }

    private void generateRooms() {
        Random random = new Random();
        int COUNT_ROOMS = random.nextInt(3, 7);

        for (int i = 0; i < COUNT_ROOMS; i++) {
            rooms.add(new Room(
                    random.nextInt(1, WIDTH - 10),
                    random.nextInt(1, HEIGHT - 8),
                    random.nextInt(4, 10),
                    random.nextInt(3, 8)
            ));
        }

        for (var room : rooms) {
            for (int y = room.y; y < room.y + room.height; y++) {
                for (int x = room.x; x < room.x + room.width; x++) {
                    map[y][x] = '.';
                }
            }
        }
        connectRooms();
        addWalls();
        addExit();
    }

    private void connectRooms() {
        for (int i = 0; i < rooms.size() - 1; i++) {
            int x1 = rooms.get(i).getCenterX(), y1 = rooms.get(i).getCenterY();
            int x2 = rooms.get(i + 1).getCenterX(), y2 = rooms.get(i + 1).getCenterY();

            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                if (map[y1][x] == ' ') map[y1][x] = '.';
            }

            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                if (map[y][x2] == ' ') map[y][x2] = '.';
            }
        }
    }

    private void addWalls() {
        for (int y = 1; y < HEIGHT; y++) {
            for (int x = 1; x < WIDTH; x++) {

                if (map[y][x] == '.') {
                    try {
                        for (int neighY = -1; neighY <= 1; neighY++) {
                            for (int neighX = -1; neighX <= 1; neighX++) {

                                if (map[y + neighY][x + neighX] == ' ') {
                                    map[y + neighY][x + neighX] = '#';
                                }

                            }
                        }
                    } catch (ArrayIndexOutOfBoundsException e) {
                        System.out.println("Что-то не так");
                    }

                }
            }
        }

    }

    private void generatePlayer() {
        Random random = new Random();
        Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));
        player = new Player();
        int x = randomRoom.getCenterX();
        int y = randomRoom.getCenterY();
        player.setX(x);
        player.setY(y);
    }

    private void addExit() {
        Random random = new Random();
        Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));

        int randX = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth());
        int randY = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight());

        map[randY][randX] = '>';
    }

    private void draw() throws IOException {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {

                if (!explored[y][x]) continue;

                if (visible[y][x]){

                    if (player.getX() == x && player.getY() == y) {
                        graphics.setForegroundColor(TextColor.ANSI.WHITE_BRIGHT);
                        graphics.setCharacter(x, y, '@');
                    } else {
                        char tile = map[y][x];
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
                    graphics.setCharacter(x, y, map[y][x]);
                }

            }

        }

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(1, screen.getTerminalSize().getRows() - 1, "wasd - ходить i - инвентарь");
        graphics.putString(1, 0, "уровень - " + levelRoom);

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

            if (map[newY][newX] != '#') {
                player.setX(newX);
                player.setY(newY);
            }

            if (map[player.getY()][player.getX()] == '>') {
                levelRoom++;
                generateLevel();
            }
        }
    }
}
