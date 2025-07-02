package org.chypakk;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Game {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;

    private char[][] map;
    private final List<Room> rooms;
    private Scanner inputScanner;

    private Player player;

    public Game() {
        rooms = new ArrayList<>();
        init();
        inputScanner = new Scanner(System.in);
    }

    public void start() {
        while (true){
            draw();
            waitForPlayerInput();
        }
    }

    private void init() {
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
        Room randomRoom = rooms.get(randInt( rooms.size()));
        player = new Player();
        int x = randomRoom.getCenterX();
        int y = randomRoom.getCenterY();
        player.setX(x);
        player.setY(y);


    }

    private int randInt( int right) {
        Random random = new Random();
        return random.nextInt(0, right);
    }

    private void draw() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (player.getX() == x && player.getY() == y)  System.out.print('@');
                else System.out.print(map[y][x]);
            }
            System.out.println();
        }
    }

    private void waitForPlayerInput() {
        System.out.print("Ваш ход [wasd?]: ");
        char input = inputScanner.nextLine().toLowerCase().charAt(0);
        int newX = player.getX(), newY = player.getY();

        switch (input) {
            case 'w': newY--; break;
            case 's': newY++; break;
            case 'a': newX--; break;
            case 'd': newX++; break;
        }

        if (map[newY][newX] != '#') {
            player.setX(newX);
            player.setY(newY);
        }
    }
}
