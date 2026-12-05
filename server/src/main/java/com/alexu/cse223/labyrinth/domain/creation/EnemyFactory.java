package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Defines the Factory Method used to create movable enemies.
 *
 * <p>Each concrete factory decides which enemy implementation to instantiate, so callers can
 * create enemies without depending on concrete model classes.
 *
 * @see GuardianFactory
 * @see MovableEnemy
 */
public interface EnemyFactory {

    /**
     * Creates an enemy at the given start position.
     *
     * @param start the initial position of the enemy; must not be {@code null}
     * @return a new enemy positioned at {@code start}, never {@code null}
     * @throws NullPointerException if {@code start} is {@code null}
     */
    MovableEnemy create(Position start);
}
