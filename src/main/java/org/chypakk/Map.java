package org.chypakk;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Map {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 24;

    private char[][] map;

    public Map() {
        init();
    }

    public void init(){
        map = new char[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                map[y][x] = ' ';
            }
        }

        generateRooms();
    }

    private void generateRooms() {
        List<Room> rooms = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(
                    random.nextInt(1, WIDTH - 10),
                    random.nextInt(1, HEIGHT - 5),
                    random.nextInt(4, 10),
                    random.nextInt(3, 8)
            ));
        }

        for (var room : rooms){
            for (int y = room.y; y < room.y + room.height; y++) {
                for (int x = room.x; x < room.x + room.width; x++) {
                    map[y][x] = '.';
                }
            }
        }

        addWalls();
    }
    
    private void addWalls(){
        for (int y = 1; y < HEIGHT; y++) {
            for (int x = 1; x < WIDTH; x++) {
                
                if (map[y][x] == '.'){

                    for (int neighY = -1; neighY <= 1; neighY++) {
                        for (int neighX = -1; neighX <= 1; neighX++) {

                            if (map[y + neighY][x + neighX] == ' '){
                                map[y + neighY][x + neighX] = '#';
                            }

                        }
                    }    
                    
                }
            }
        }
    }

    private void connectRooms(){

    }

    public void draw(){
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                System.out.print(map[y][x]);
            }
            System.out.println();
        }
    }
}
