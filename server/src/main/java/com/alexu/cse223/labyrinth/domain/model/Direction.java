package com.alexu.cse223.labyrinth.domain.model;

/**
 * Defines the four cardinal directions in which the hero and enemies can move.
 *
 * <p>With the maze's top-left origin, {@link #UP} decreases the row index, {@link #DOWN}
 * increases the row index, {@link #LEFT} decreases the column index, and {@link #RIGHT}
 * increases the column index.
 *
 * @see Position
 * @see Maze
 */
public enum Direction { UP, DOWN, LEFT, RIGHT }
