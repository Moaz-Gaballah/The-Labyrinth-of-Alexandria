package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

public final class Compass {

    private Compass() {}

    public static Position nearestExit(Position from, List<Position> exits) {
        if (exits.isEmpty()) {
            throw new IllegalArgumentException("Maze has no exits");
        }
        Position nearest = exits.get(0);
        int nearestDistance = squaredDistance(from, nearest);
        for (Position exit : exits) {
            int distance = squaredDistance(from, exit);
            if (distance < nearestDistance) {
                nearest = exit;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    public static double bearing(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        double degrees = Math.toDegrees(Math.atan2(dx, -dy));
        return (degrees + 360) % 360;
    }

    private static int squaredDistance(Position a, Position b) {
        int dx = a.x() - b.x();
        int dy = a.y() - b.y();
        return dx * dx + dy * dy;
    }
}