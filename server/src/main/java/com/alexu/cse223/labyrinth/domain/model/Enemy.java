package com.alexu.cse223.labyrinth.domain.model;

/**
 * Defines the read-only position contract for an enemy.
 *
 * <p>Read-only collaborators use this interface to inspect an enemy's location without changing
 * it. Concrete enemies normally implement the mutable {@link MovableEnemy} subinterface.
 *
 * @see MovableEnemy
 * @see Guardian
 */
public interface Enemy {
    /**
     * Returns the enemy's current grid position.
     *
     * @return the current position, never {@code null}
     */
    Position position();
}
