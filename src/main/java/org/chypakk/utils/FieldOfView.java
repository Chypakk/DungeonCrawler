package org.chypakk.utils;

import org.chypakk.GameMap;
import org.chypakk.model.Player;

public class FieldOfView {
    public static void calculatePlayerVisible(GameMap map, Player player, int radius) {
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

    public static boolean hasLineOfSight(GameMap map, int xFrom, int yFrom, int xTo, int yTo) {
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
}
