package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;

/**
 * Represents a movable guardian enemy that patrols or chases the hero.
 *
 * <p>The guardian stores only its current position. Movement decisions are made by an enemy
 * movement strategy, which supplies the next position to {@link #moveTo(Position)}.
 *
 * <p>This class is not thread-safe.
 *
 * @see MovableEnemy
 * @see Enemy
 */
public class Guardian implements MovableEnemy {

    private Position position;

    /**
     * Creates a guardian at the given position.
     *
     * @param start the initial position; must not be {@code null}
     * @throws NullPointerException if {@code start} is {@code null}
     */
    public Guardian(Position start) {
        this.position = Objects.requireNonNull(start, "start");
    }

    /**
     * Returns the guardian's current position.
     *
     * @return the current position, never {@code null}
     */
    @Override
    public Position position() {
        return this.position;
    }

    /**
     * Moves the guardian to the given position.
     *
     * @param target the next position; must not be {@code null}
     * @throws NullPointerException if {@code target} is {@code null}
     */
    @Override
    public void moveTo(Position target) {
        this.position = Objects.requireNonNull(target, "target");
    }
}
