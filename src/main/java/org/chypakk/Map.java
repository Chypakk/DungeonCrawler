package org.chypakk;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Map {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;

    private char[][] map;

    private final List<Room> rooms;

    private Player player;

    public Map() {
        rooms = new ArrayList<>();
        init();
    }

    public void init() {
        map = new char[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                map[y][x] = ' ';
            }
        }

        generateRooms();
        generatePlayer();
    }

    private void generateRooms() {
        Random random = new Random();
        int COUNT_ROOMS = 5;

        for (int i = 0; i < COUNT_ROOMS; i++) {
            rooms.add(new Room(
                    random.nextInt(1, WIDTH - 10),
                    random.nextInt(1, HEIGHT - 5),
                    random.nextInt(4, 10),
                    random.nextInt(4, 8)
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

                    for (int neighY = -1; neighY <= 1; neighY++) {
                        for (int neighX = -1; neighX <= 1; neighX++) {

                            if (map[y + neighY][x + neighX] == ' ') {
                                map[y + neighY][x + neighX] = '#';
                            }

                        }
                    }

                }
            }
        }
    }

    private void generatePlayer() {
        Room randomRoom = rooms.get(randInt(0, rooms.size()));
        player = new Player();
        int x = randomRoom.getCenterX();
        int y = randomRoom.getCenterY();
        player.setX(x);
        player.setY(y);

        map[y][x] = '@';
    }

    private int randInt(int left, int right) {
        Random random = new Random();
        return random.nextInt(left, right);
    }

    public void draw() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                System.out.print(map[y][x]);
            }
            System.out.println();
        }
    }
}
