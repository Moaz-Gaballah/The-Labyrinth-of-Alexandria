package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An {@link EnemyMovementStrategy} for the {@code "HARD"} level that pursues the hero along a
 * shortest path.
 *
 * <p>If no path to the hero exists through currently legal cells, the enemy falls back to a
 * uniformly random legal move.
 */
@Component
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /**
     * Returns the level identifier {@code "HARD"}.
     *
     * @return {@code "HARD"}
     */
    @Override
    public String levelId() {
        return "HARD";
    }

    /**
     * Selects the first step along a shortest legal path toward the hero, or a random legal move
     * if unreachable.
     *
     * <p>Returns the enemy's current position if no legal moves are available.
     *
     * @param enemy the enemy to move; must not be {@code null}
     * @param context the current movement context; must not be {@code null}
     * @return the chosen next position, or the enemy's current position if blocked
     * @throws NullPointerException if {@code enemy} or {@code context} is {@code null}
     */
    @Override
    public Position nextMove(Enemy enemy, MovementContext context) {
        Position current = enemy.position();
        List<Position> moves = MovementRules.legalMoves(current, context);
        if (moves.isEmpty()) {
            return current;
        }

        Position step = firstStepTowards(current, context.hero(), context);
        if (step != null) {
            return step;
        }
        return moves.get(context.random().nextInt(moves.size()));
    }

    /**
     * Finds the first legal step from {@code start} along a breadth-first shortest path to
     * {@code target}, or {@code null} if unreachable.
     */
    private static Position firstStepTowards(Position start, Position target,
                                             MovementContext context) {
        Set<Position> visited = new HashSet<>();
        Map<Position, Position> firstStep = new HashMap<>();
        Deque<Position> queue = new ArrayDeque<>();

        visited.add(start);
        for (Position move : MovementRules.legalMoves(start, context)) {
            visited.add(move);
            firstStep.put(move, move);
            queue.add(move);
        }

        while (!queue.isEmpty()) {
            Position cell = queue.poll();
            if (cell.equals(target)) {
                return firstStep.get(cell);
            }
            for (Position next : MovementRules.legalMoves(cell, context)) {
                if (visited.add(next)) {
                    firstStep.put(next, firstStep.get(cell));
                    queue.add(next);
                }
            }
        }
        return null;
    }
}