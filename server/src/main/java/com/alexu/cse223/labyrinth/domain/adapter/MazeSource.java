package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Defines the Adapter participant that converts an external maze format into a domain
 * {@link Maze}.
 *
 * <p>Implementations hide where and how maze definitions are stored. Callers depend only on this
 * interface, so the JSON and legacy text formats can be swapped without changing game code.
 *
 * @see JsonMazeSource
 * @see TextMazeAdapter
 */
public interface MazeSource {

    /**
     * Loads and validates a maze.
     *
     * @param mazeId the format-specific maze identifier; must not be blank
     * @return the loaded maze, never {@code null}
     * @throws InvalidMazeException if the maze is missing, malformed, or violates maze invariants
     */
    Maze load(String mazeId);
}
