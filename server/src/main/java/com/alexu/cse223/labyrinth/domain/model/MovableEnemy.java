package com.alexu.cse223.labyrinth.domain.model;

/**
 * Defines an enemy whose position can be changed by the game engine.
 *
 * <p>This interface extends {@link Enemy} with the mutation required during the enemy turn.
 *
 * @see Guardian
 * @see Enemy
 */
public interface MovableEnemy extends Enemy {
    /**
     * Moves the enemy to the given position.
     *
     * @param target the next position; must not be {@code null}
     * @throws NullPointerException if {@code target} is {@code null}
     */
    void moveTo(Position target);
}
