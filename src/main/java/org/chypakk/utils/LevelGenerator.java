package org.chypakk.utils;

import org.chypakk.model.Cell;
import org.chypakk.model.actors.Enemy;
import org.chypakk.GameMap;
import org.chypakk.model.actors.Goblin;
import org.chypakk.model.actors.Ork;
import org.chypakk.model.actors.Player;
import org.chypakk.model.Room;
import org.chypakk.model.items.HealthPotion;
import org.chypakk.model.items.Item;
import org.chypakk.model.items.Sword;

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

        rooms.add(new Room(
                        random.nextInt(2, map.getWidth() - 11),
                        random.nextInt(2, map.getHeight() - 9),
                        random.nextInt(4, 10),
                        random.nextInt(3, 8)
                )
        );

        for (int i = 1; i < COUNT_ROOMS; i++) {
            Room prevRoom = rooms.get(i-1);
            Room newRoom = null;

            while(!isRoomLocatedMap(newRoom)){
                newRoom = generateRoomNear(prevRoom);
            }

            rooms.add(newRoom);
        }

        for (var room : rooms) {
            for (int y = room.getY(); y < room.getY() + room.getHeight(); y++) {
                for (int x = room.getX(); x < room.getX() + room.getWidth(); x++) {
                    Cell cell = map.getCell(x, y);
                    cell.setType("room");
                }
            }
        }
        connectRooms();
        addWalls();

        addDecorations();

        smoothMap();
        addExit();

    }

    private Room generateRoomNear(Room prevRoom) {
        int prevCenterX = prevRoom.getCenterX(), prevCenterY = prevRoom.getCenterY();

        double angle = random.nextDouble() * 2 * Math.PI;
        double distance = random.nextDouble(0.1, 1.0) * 30;
        int offsetX = (int)(Math.cos(angle) * distance);
        int offsetY = (int)(Math.sin(angle) * distance);

        int width = random.nextInt(4, 10);
        int height = random.nextInt(3, 8);

        int centerX = prevCenterX + offsetX;
        int centerY = prevCenterY + offsetY;

        int x = centerX - width / 2;
        int y = centerY - height / 2;

        return new Room(x, y, width, height);
    }

    private boolean isRoomLocatedMap(Room room) {
        if (room == null) return false;

        return room.getX() >= 2
               && room.getY() >= 2
               && room.getX() + room.getWidth() <= map.getWidth() - 2
               && room.getY() + room.getHeight() <= map.getHeight() - 2;
    }

    private void connectRooms() {
        Cell cell;
        for (int i = 0; i < rooms.size() - 1; i++) {
            int x1 = rooms.get(i).getCenterX(), y1 = rooms.get(i).getCenterY();
            int x2 = rooms.get(i + 1).getCenterX(), y2 = rooms.get(i + 1).getCenterY();

            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                cell = map.getCell(x, y1);
                if (cell.getType().equals("empty")) cell.setType("room");
            }

            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                cell = map.getCell(x2, y);
                if (cell.getType().equals("empty")) cell.setType("room");
            }
        }
    }

    private void addWalls() {
        Cell cell;
        for (int y = 1; y < map.getHeight(); y++) {
            for (int x = 1; x < map.getWidth(); x++) {

                if (map.getCell(x, y).getType().equals("room")) {
                    try {
                        for (int neighY = -1; neighY <= 1; neighY++) {
                            for (int neighX = -1; neighX <= 1; neighX++) {
                                cell = map.getCell(x + neighX, y + neighY);
                                if (cell.getType().equals("empty")) {
                                    cell.setTile('#');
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

    private void addDecorations() {
        for (Room room : rooms) {
            addRandomDots(room);
        }
    }

    private void addRandomDots(Room room) {
        int dotCount = (room.getWidth() * room.getHeight()) / 5;

        for (int i = 0; i < dotCount; i++) {
            int rx = room.getX() + 1 + random.nextInt(room.getWidth() - 1);
            int ry = room.getY() + 1 + random.nextInt(room.getHeight() - 1);

            if (map.getTile(rx, ry) == ' ') {
                if (random.nextInt(2) == 1) {
                    map.setTile(rx, ry, '.');
                } else {
                    map.setTile(rx, ry, ',');
                }
            }
        }
    }

    private void addExit() {
        Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));

        int randX, randY;
        Cell cell;
        do {
            randX = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth());
            randY = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight());
            cell = map.getCell(randX, randY);
        } while (countAdjacentWalls(randX, randY) == 2 || cell.getEntity() != null);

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
                        newTiles[y][x] = '.';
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

    public void generateItem() {
        int itemCount = random.nextInt(rooms.size() - 1);

        System.out.println("Items count - " + itemCount);

        Cell cell;
        for (int i = 0; i < itemCount; i++) {
            int x, y;
            do {
                Room randomRoom = rooms.get(random.nextInt(rooms.size()));
                x = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth() - 1);
                y = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight() - 1);
                cell = map.getCell(x, y);
            } while (!cell.isWalkable() && cell.getEntity() != null);

            Item item = new Sword(1);
            map.getCell(x, y).setEntity(item);
        }
    }

    public Player generatePlayer() {

        Player player = new Player();
        Cell cell;
        int x, y;
        do {
            Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));
            x = randomRoom.getCenterX();
            y = randomRoom.getCenterY();
            cell = map.getCell(x, y);
        } while (!cell.isWalkable() && cell.getEntity() != null);
        map.getCell(x, y).setEntity(player);

        return player;
    }

    public void placePlayer(Player player) {

        int x, y;
        Cell cell;
        do {
            Room randomRoom = rooms.get(random.nextInt(rooms.size()));
            x = randomRoom.getCenterX();
            y = randomRoom.getCenterY();
            cell = map.getCell(x, y);
        } while (!cell.isWalkable() && cell.getEntity() != null);
        map.getCell(x, y).setEntity(player);
    }

    public void generateEnemies() {

        int enemiesCount = rooms.size() - 2;
        if (enemiesCount <= 0) return;

        System.out.println("Enemies count - " + enemiesCount);

        int x, y;
        Cell cell;
        for (int i = 0; i < enemiesCount; i++) {

            do {
                Room randomRoom = rooms.get(random.nextInt(0, rooms.size()));
                x = random.nextInt(randomRoom.getX() + 1, randomRoom.getX() + randomRoom.getWidth() - 1);
                y = random.nextInt(randomRoom.getY() + 1, randomRoom.getY() + randomRoom.getHeight() - 1);
                cell = map.getCell(x, y);
            } while (!cell.isWalkable() || cell.getEntity() != null || playerAround(cell));
            Enemy enemy = getRandomEnemy();
            map.getCell(x, y).setEntity(enemy);
        }
    }

    private boolean playerAround(Cell cell) {
        int xCell = cell.getX();
        int yCell = cell.getY();

        for (int y = -1; y <= 1; y++) {
            for (int x = -1; x <= 1; x++) {
                Cell checkCell = map.getCell(xCell + x, yCell + y);
                if (checkCell.getEntity() instanceof Player) return true;
            }
        }

        return false;
    }

    private Enemy getRandomEnemy() {
        return switch (random.nextInt(2)) {
            case 1 -> new Ork();
            default -> new Goblin();
        };
    }
}
