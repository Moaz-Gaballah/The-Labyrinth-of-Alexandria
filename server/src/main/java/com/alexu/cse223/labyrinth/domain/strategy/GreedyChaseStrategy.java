package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * An {@link EnemyMovementStrategy} for the {@code "MEDIUM"} level that greedily chases the hero
 * within a configured Manhattan radius.
 *
 * <p>If the hero is outside the radius or no legal move reduces the distance, the enemy falls back
 * to a uniformly random legal move.
 */
@Component
public class GreedyChaseStrategy implements EnemyMovementStrategy {

    private static final int DEFAULT_RADIUS = 5;

    private final int radius;

    /**
     * Creates a greedy chase strategy with the default chase radius of {@code 5} cells.
     */
    public GreedyChaseStrategy() {
        this(DEFAULT_RADIUS);
    }

    /**
     * Creates a greedy chase strategy with the specified chase radius.
     *
     * @param radius the maximum Manhattan distance within which the enemy chases the hero
     */
    public GreedyChaseStrategy(int radius) {
        this.radius = radius;
    }

    /**
     * Returns the level identifier {@code "MEDIUM"}.
     *
     * @return {@code "MEDIUM"}
     */
    @Override
    public String levelId() {
        return "MEDIUM";
    }

    /**
     * Selects the next move for the enemy, chasing the hero greedily when within range or moving
     * randomly otherwise.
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

        Position hero = context.hero();
        int currentDistance = manhattan(current, hero);
        if (currentDistance <= radius) {
            Position closest = closestTo(hero, moves);
            if (manhattan(closest, hero) < currentDistance) {
                return closest;
            }
        }
        return moves.get(context.random().nextInt(moves.size()));
    }

    private static Position closestTo(Position target, List<Position> moves) {
        Position closest = moves.get(0);
        int closestDistance = manhattan(closest, target);
        for (Position move : moves) {
            int distance = manhattan(move, target);
            if (distance < closestDistance) {
                closest = move;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private static int manhattan(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }
}