package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;

/**
 * Defines the read-only maze operations required by enemy movement and event projection.
 *
 * <p>Implementations must provide consistent answers for walkability, floor cells, the entrance,
 * and exits. The interface hides mutation and grid storage details from callers.
 *
 * @see Maze
 */
public interface MazeView {
    /**
     * Returns whether an enemy may occupy the given position.
     *
     * @param position the position to test; may be {@code null}
     * @return {@code true} if the position is inside the maze and is not a wall, otherwise
     *     {@code false}
     */
    boolean isEnemyWalkable(Position position);

    /**
     * Returns every floor position in the maze.
     *
     * @return an unmodifiable list of floor positions, never {@code null}
     */
    List<Position> floorCells();

    /**
     * Returns the maze's entrance position.
     *
     * @return the entrance position, never {@code null}
     * @throws IllegalStateException if the maze has no entrance
     */
    Position entrance();

    /**
     * Returns every exit position in the maze.
     *
     * @return an unmodifiable list of exit positions, never {@code null}
     */
    List<Position> exits();
}
