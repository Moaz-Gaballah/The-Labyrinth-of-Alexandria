package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * An {@link EnemyMovementStrategy} for the {@code "EASY"} level that moves enemies to a uniformly
 * random legal adjacent cell.
 */
@Component
public class RandomWalkStrategy implements EnemyMovementStrategy {

    /**
     * Returns the level identifier {@code "EASY"}.
     *
     * @return {@code "EASY"}
     */
    @Override
    public String levelId() {
        return "EASY";
    }

    /**
     * Selects a uniformly random legal move for the enemy, or keeps it in place if no legal move
     * exists.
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
        return moves.get(context.random().nextInt(moves.size()));
    }
}