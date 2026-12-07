package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Guardian;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Creates {@link Guardian} enemies through the {@link EnemyFactory} Factory Method.
 *
 * <p>Guardians are the standard chasing enemy of the labyrinth. Their movement is decided later
 * by an enemy movement strategy.
 *
 * @see EnemyFactory
 * @see Guardian
 */
public class GuardianFactory implements EnemyFactory {

    /**
     * Creates a guardian at the given start position.
     *
     * @param start the initial position of the guardian; must not be {@code null}
     * @return a new guardian positioned at {@code start}, never {@code null}
     * @throws NullPointerException if {@code start} is {@code null}
     */
    @Override
    public MovableEnemy create(Position start) {
        return new Guardian(start);
    }
}
