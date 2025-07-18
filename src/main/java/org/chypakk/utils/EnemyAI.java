package org.chypakk.utils;

import org.chypakk.model.Cell;
import org.chypakk.model.actors.Enemy;
import org.chypakk.GameMap;
import org.chypakk.model.actors.Player;

import java.util.*;

public class EnemyAI {

    private static final Random random = new Random();

    public static void updateEnemies(List<Enemy> enemies, Player player, GameMap map) {

        Set<Cell> occupiedCells = new HashSet<>(enemies.size() + 1);

        occupiedCells.add(map.getCell(player.getX(), player.getY()));
        occupiedCells.addAll(enemies.stream().map(en -> map.getCell(en.getX(), en.getY())).toList());

        for (Enemy enemy : enemies) {
            enemy.setAlert(FieldOfView.calculateEnemyVisible(map, enemy, player));

            Cell currentCell = map.getCell(enemy.getX(), enemy.getY());
            occupiedCells.remove(currentCell);

            if (enemy.isAlert()) {
                moveToPlayer(enemy, occupiedCells, player, map);
            } else {
                wanderRandomly(enemy, occupiedCells, map);
            }

            occupiedCells.add(map.getCell(enemy.getX(), enemy.getY()));
        }
    }


    private static void moveToPlayer(Enemy enemy, Set<Cell> occupiedCells, Player player, GameMap map) {
        int dx = Integer.compare(player.getX(), enemy.getX());
        int dy = Integer.compare(player.getY(), enemy.getY());
        int distX = Math.abs(player.getX() - enemy.getX());
        int distY = Math.abs(player.getY() - enemy.getY());
        int newX = enemy.getX() + dx;
        int newY = enemy.getY() + dy;

        if (distX == 1 && distY == 1) {
            List<Cell> possibleMoves = new ArrayList<>(2);


            if (isCellFree(map.getCell(newX, enemy.getY()), occupiedCells)) {
                possibleMoves.add(map.getCell(newX, enemy.getY()));
            }


            if (isCellFree(map.getCell(enemy.getX(), newY), occupiedCells)) {
                possibleMoves.add(map.getCell(enemy.getX(), newY));
            }

            if (!possibleMoves.isEmpty()) {
                Cell targetCell = possibleMoves.get(random.nextInt(possibleMoves.size()));
                map.moveEnemy(enemy, targetCell);
            }
            return;
        }

        if (dx != 0 && isCellFree(map.getCell(newX, enemy.getY()), occupiedCells)) {
            map.moveEnemy(enemy, map.getCell(newX, enemy.getY()));
        } else if (dy != 0 && isCellFree(map.getCell(enemy.getX(), newY), occupiedCells)) {
            map.moveEnemy(enemy, map.getCell(enemy.getX(), newY));
        }
    }

    private static void wanderRandomly(Enemy enemy, Set<Cell> occupiedCells, GameMap map) {
        int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        List<int[]> possibleMoves = new ArrayList<>();

        for (int[] dir : directions) {
            int nearX = enemy.getX() + dir[0];
            int nearY = enemy.getY() + dir[1];

            Cell possibleCell = map.getCell(nearX, nearY);

            if (isCellFree(possibleCell, occupiedCells)) {
                possibleMoves.add(dir);
            }
        }

        if (!possibleMoves.isEmpty()) {
            int[] move = possibleMoves.get(random.nextInt(possibleMoves.size()));
            Cell cell = map.getCell(enemy.getX() + move[0], enemy.getY() + move[1]);
            map.moveEnemy(enemy, cell);

        }
    }

    private static boolean isCellFree(Cell cell, Set<Cell> occupiedCells) {
        return cell != null && cell.isWalkable() && !occupiedCells.contains(cell);
    }
}
