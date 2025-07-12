package org.chypakk.utils;

import org.chypakk.model.actors.Enemy;
import org.chypakk.GameMap;
import org.chypakk.model.actors.Goblin;
import org.chypakk.model.actors.Ork;
import org.chypakk.model.actors.Player;
import org.chypakk.model.Room;
import org.chypakk.model.items.HealthPotion;
import org.chypakk.model.items.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LevelGenerator {
    private final GameMap map;
    private final Random random;
    private final List<Room> rooms;

    public LevelGenerator(GameMap gameMap) {
        this.map = gameMap;
        this.random = new Random();
        this.rooms = new ArrayList<>();
    }

    public void generate() {
        generateRooms();
    }

    private void generateRooms() {
        int COUNT_ROOMS = random.nextInt(3, 7);

        for (int i = 0; i < COUNT_ROOMS; i++) {
            rooms.add(new Room(
                    random.nextInt(2, map.getWidth() - 11),
                    random.nextInt(2, map.getHeight() - 9),
                    random.nextInt(4, 10),
                    random.nextInt(3, 8)
            ));
        }

        for (var room : rooms) {
            for (int y = room.getY(); y < room.getY() + room.getHeight(); y++) {
                for (int x = room.getX(); x < room.getX() + room.getWidth(); x++) {
                    map.setTile(x, y, '.');
                }
            }
        }
        connectRooms();
        addWalls();
        smoothMap();
        addExit();

    }


    private void connectRooms() {
        for (int i = 0; i < rooms.size() - 1; i++) {
            int x1 = rooms.get(i).getCenterX(), y1 = rooms.get(i).getCenterY();
            int x2 = rooms.get(i + 1).getCenterX(), y2 = rooms.get(i + 1).getCenterY();

            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                if (map.getTile(x, y1) == ' ') map.setTile(x, y1, '.');
            }

            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                if (map.getTile(x2, y) == ' ') map.setTile(x2, y, '.');
            }
        }
    }

    private void addWalls() {
        for (int y = 1; y < map.getHeight(); y++) {
            for (int x = 1; x < map.getWidth(); x++) {

                if (map.getTile(x, y) == '.') {
                    try {
                        for (int neighY = -1; neighY <= 1; neighY++) {
                            for (int neighX = -1; neighX <= 1; neighX++) {

                                if (map.getTile(x + neighX, y + neighY) == ' ') {
                                    map.setTile(x + neighX, y + neighY, '#');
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

    private void addExit() {
        Random random = new Random();
        Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));

        int randX, randY;

        do {
            randX = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth());
            randY = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight());
        }while (countAdjacentWalls(randX, randY) == 2);

        map.setTile(randX, randY, '>');
    }

    private void smoothMap() {
        char[][] newTiles = new char[map.getHeight()][map.getWidth()];
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                newTiles[y][x] = map.getTile(x, y);
            }
        }

        for (int y = 1; y < map.getHeight() - 1; y++) {
            for (int x = 1; x < map.getWidth() - 1; x++) {
                if (map.getTile(x, y) == '#') {
                    int wallCount = countAdjacentWalls(x, y);


                    if (wallCount < 2) {
                        newTiles[y][x] = ' ';
                    }
                }
            }
        }

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                map.setTile(x, y, newTiles[y][x]);
            }
        }
    }

    private int countAdjacentWalls(int x, int y) {
        int count = 0;
        for (int ny = -1; ny <= 1; ny++) {
            for (int nx = -1; nx <= 1; nx++) {
                if (nx == 0 && ny == 0) continue;

                int checkX = x + nx;
                int checkY = y + ny;

                if (map.isInBounds(checkX, checkY) &&
                        map.getTile(checkX, checkY) == '#') {
                    count++;
                }
            }
        }
        return count;
    }

    public void generateEnemies(List<Enemy> enemies, Player player) {

        int enemiesCount = rooms.size() - 2;
        if (enemiesCount <= 0) return;

        System.out.println("Enemies count - " + enemiesCount);

        int x, y, playerX, playerY;
        playerX = player.getX();
        playerY = player.getY();

        for (int i = 0; i < enemiesCount; i++) {

            do {
                Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));
                x = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth() - 1);
                y = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight() - 1);

            } while (x == playerX && y == playerY && map.getTile(x, y) != '.');

            Enemy enemy = getRandomEnemy();
            enemy.setX(x);
            enemy.setY(y);

            enemies.add(enemy);
        }
    }

    public Player generatePlayer() {
        Random random = new Random();

        Player player = new Player();
        int x, y;
        do {
            Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));
            x = randomRoom.getCenterX();
            y = randomRoom.getCenterY();
        } while (map.getTile(x, y) != '.');

        player.setX(x);
        player.setY(y);

        return player;
    }

    public void placePlayer(Player player) {

        int x, y;
        do {
            Room randomRoom = rooms.get(new Random().nextInt(rooms.size()));
            x = randomRoom.getCenterX();
            y = randomRoom.getCenterY();
        } while (map.getTile(x, y) != '.');

        player.setX(x);
        player.setY(y);
    }

    public void generateItem(GameMap map, List<Item> items) {
        Random random = new Random();
        int itemCount = random.nextInt(rooms.size() - 1);

        System.out.println("Items count - " + itemCount);

        for (int i = 0; i < itemCount; i++) {
            int x, y;
            do {
                Room randomRoom = rooms.get(new Random().nextInt(rooms.size()));
                x = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth() - 1);
                y = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight() - 1);
            } while (map.getTile(x, y) != '.');

            Item item = new HealthPotion();
            item.setX(x);
            item.setY(y);
            items.add(item);
        }
    }

    private Enemy getRandomEnemy() {
        return switch (new Random().nextInt(2)) {
            case 1 -> new Ork();
            default -> new Goblin();
        };
    }
}
