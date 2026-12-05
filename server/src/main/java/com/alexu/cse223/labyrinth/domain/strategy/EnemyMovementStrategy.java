package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Strategy defining how an enemy selects its next move on a given difficulty level.
 */
public interface EnemyMovementStrategy {

    /**
     * Returns the unique level identifier associated with this strategy.
     *
     * @return the level identifier, never {@code null}
     */
    String levelId();

    /**
     * Computes the next position for the given enemy within the current movement context.
     *
     * @param enemy the enemy to move; must not be {@code null}
     * @param context the current maze and occupancy context; must not be {@code null}
     * @return the chosen destination position, never {@code null}
     */
    Position nextMove(Enemy enemy, MovementContext context);
}
