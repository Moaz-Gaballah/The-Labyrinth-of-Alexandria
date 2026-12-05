package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

/**
 * Utility class for computing exit proximity and directional bearings on the maze grid.
 */
public final class Compass {

    private Compass() {}

    /**
     * Finds the exit closest to the given position using Euclidean distance.
     *
     * <p>Ties are broken by selecting the exit that appears earliest in {@code exits}.
     *
     * @param from the reference position; must not be {@code null}
     * @param exits the candidate exit positions; must not be {@code null} or empty
     * @return the closest exit position from {@code exits}
     * @throws IllegalArgumentException if {@code exits} is empty
     * @throws NullPointerException if {@code from}, {@code exits}, or any element in {@code exits}
     *         is {@code null}
     */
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

    /**
     * Calculates the compass bearing in degrees from one position to another.
     *
     * <p>North (decreasing {@code y}) is {@code 0} degrees, and angles increase clockwise in the
     * range {@code [0, 360)}.
     *
     * @param from the starting position; must not be {@code null}
     * @param to the target position; must not be {@code null}
     * @return the clockwise bearing in degrees from north, in the range {@code [0, 360)}
     * @throws NullPointerException if {@code from} or {@code to} is {@code null}
     */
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