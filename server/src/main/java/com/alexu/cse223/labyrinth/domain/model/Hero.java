package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;

/**
 * Represents the player-controlled hero and tracks position, lives, and collected gems.
 *
 * <p>A new hero starts with {@link #INITIAL_LIVES} lives and can hold at most
 * {@link #MAX_LIVES}. Collecting a gem increases the collected count and restores one life, up to
 * the cap. Losing a life never reduces the count below zero.
 *
 * <p>This class is not thread-safe.
 *
 * @see GameState
 * @see Maze
 */
public class Hero {

    /**
     * The number of lives a hero has when a game starts.
     */
    public static final int INITIAL_LIVES = 3;

    /**
     * The maximum number of lives a hero can hold.
     */
    public static final int MAX_LIVES = 5;

    private Position position;
    private int lives;
    private int gemsCollected;

    /**
     * Creates a hero at the given position with {@link #INITIAL_LIVES} lives and zero collected
     * gems.
     *
     * @param start the initial position; must not be {@code null}
     * @throws NullPointerException if {@code start} is {@code null}
     */
    public Hero(Position start) {
        this.position = Objects.requireNonNull(start, "start");
        this.lives = INITIAL_LIVES;
        this.gemsCollected = 0;
    }

    /**
     * Returns the hero's current grid position.
     *
     * @return the current position, never {@code null}
     */
    public Position position() {
        return this.position;
    }

    /**
     * Returns the number of lives the hero has remaining.
     *
     * @return a value between {@code 0} and {@link #MAX_LIVES}, inclusive
     */
    public int lives() {
        return this.lives;
    }

    /**
     * Returns the total number of gems the hero has collected in this game.
     *
     * @return the collected gem count, never negative
     */
    public int gemsCollected() {
        return this.gemsCollected;
    }

    /**
     * Moves the hero to the given position.
     *
     * @param target the destination position; must not be {@code null}
     * @throws NullPointerException if {@code target} is {@code null}
     */
    public void moveTo(Position target) {
        this.position = Objects.requireNonNull(target, "target");
    }

    /**
     * Removes one life, stopping at zero.
     *
     * <p>Calling this method when the hero has no lives leaves the count at zero.
     */
    public void loseLife() {
        this.lives = Math.max(0, this.lives - 1);
    }

    /**
     * Records one collected gem and restores one life, up to {@link #MAX_LIVES}.
     *
     * <p>The collected gem count always increases, even when the hero is already at the life cap.
     */
    public void collectGem() {
        this.gemsCollected++;
        if (this.lives < MAX_LIVES) {
            this.lives++;
        }
    }
}
