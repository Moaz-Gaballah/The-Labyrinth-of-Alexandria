package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class defining legal single-step enemy movement on the maze grid.
 */
public final class MovementRules {

    private MovementRules() {}

    /**
     * Returns all orthogonally adjacent positions that an enemy can legally move into from the
     * given position.
     *
     * <p>A candidate cell is legal if it is enemy-walkable according to {@code context.maze()} and
     * not present in {@code context.occupied()}.
     *
     * @param from the starting position; must not be {@code null}
     * @param context the movement context providing maze walkability and occupied cells; must not
     *        be {@code null}
     * @return a list of legal adjacent positions, never {@code null}
     * @throws NullPointerException if {@code from} or {@code context} is {@code null}
     */
    public static List<Position> legalMoves(Position from, MovementContext context) {
        List<Position> candidates = List.of(
                new Position(from.x(), from.y() - 1),
                new Position(from.x(), from.y() + 1),
                new Position(from.x() - 1, from.y()),
                new Position(from.x() + 1, from.y()));

        List<Position> legal = new ArrayList<>();
        for (Position candidate : candidates) {
            if (context.maze().isEnemyWalkable(candidate)
                    && !context.occupied().contains(candidate)) {
                legal.add(candidate);
            }
        }
        return legal;
    }
}