package com.alexu.cse223.labyrinth.domain.model;

/**
 * Represents an immutable two-dimensional grid coordinate.
 *
 * <p>The coordinates are zero-based: {@code x} is the column and {@code y} is the row. The record
 * uses value-based equality and hash code, so positions can be used safely as map keys and set
 * elements.
 *
 * @param x the column index
 * @param y the row index
 * @see Maze
 */
public record Position(int x, int y) {}
