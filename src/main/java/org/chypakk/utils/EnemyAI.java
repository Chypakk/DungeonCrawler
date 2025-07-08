package org.chypakk.utils;

import org.chypakk.model.actors.Enemy;
import org.chypakk.GameMap;
import org.chypakk.model.actors.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EnemyAI {
    public static void updateEnemies(List<Enemy> enemies, Player player, GameMap map) {

        for (Enemy enemy : enemies) {
            enemy.setAlert(FieldOfView.calculateEnemyVisible(map, enemy, player));

            if (enemy.isAlert()) {
                moveToPlayer(enemy, enemies, player, map);
            } else {
                wanderRandomly(enemy, enemies, player, map);
            }
        }
    }


    private static void moveToPlayer(Enemy enemy, List<Enemy> enemies, Player player, GameMap map) {
        int dx = Integer.compare(player.getX(), enemy.getX());
        int dy = Integer.compare(player.getY(), enemy.getY());

        if (Math.abs(player.getX() - enemy.getX()) <= 1 && Math.abs(player.getY() - enemy.getY()) <= 1) {
            if (Math.abs(player.getX() - enemy.getX()) == 1 && Math.abs(player.getY() - enemy.getY()) == 1) {
                int newX = enemy.getX() + dx, newY = enemy.getY() + dy;
                if (new Random().nextInt() < 0.5) {
                    if (map.isWalkable(newX, enemy.getY()) && !isEnemyAt(enemies, newX, enemy.getY())) {
                        enemy.setX(enemy.getX() + dx);
                    }
                } else {
                    if (map.isWalkable(enemy.getX(), newY) && !isEnemyAt(enemies, enemy.getX(), newY)) {
                        enemy.setY(enemy.getY() + dy);
                    }
                }
            }
            return;
        }

        if (dx != 0 && map.isWalkable(enemy.getX() + dx, enemy.getY()) && !isEnemyAt(enemies, enemy.getX() + dx, enemy.getY())) {
            enemy.setX(enemy.getX() + dx);
        } else if (dy != 0 && map.isWalkable(enemy.getX(), enemy.getY() + dy) && !isEnemyAt(enemies, enemy.getX(), enemy.getY() + dy)) {
            enemy.setY(enemy.getY() + dy);
        }
    }

    private static void wanderRandomly(Enemy enemy, List<Enemy> enemies, Player player, GameMap map) {
        int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        List<int[]> possibleMoves = new ArrayList<>();

        for (int[] dir : directions) {
            int nearX = enemy.getX() + dir[0];
            int nearY = enemy.getY() + dir[1];

            if (map.isWalkable(nearX, nearY) &&
                    !isEnemyAt(enemies, nearX, nearY) &&
                    (player.getX() != nearX && player.getY() != nearY)) {
                possibleMoves.add(dir);
            }
        }

        if (!possibleMoves.isEmpty()) {
            int[] move = possibleMoves.get(new Random().nextInt(possibleMoves.size()));

            enemy.setX(enemy.getX() + move[0]);
            enemy.setY(enemy.getY() + move[1]);
        }
    }

    private static boolean isEnemyAt(List<Enemy> enemies, int x, int y) {
        for (Enemy e : enemies) {
            if (e.getX() == x && e.getY() == y) {
                return true;
            }
        }
        return false;
    }

}
