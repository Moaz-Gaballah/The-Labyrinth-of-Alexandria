package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

/**
 * REST DTO matching the Angular client's {@code GameStateDto} contract.
 *
 * @param gameId unique game session identifier
 * @param status current game status
 * @param level active difficulty level identifier
 * @param turn current turn number
 * @param lives remaining lives
 * @param gemsCollected gems collected so far
 * @param hero current hero position
 * @param enemies current enemy positions
 * @param gems active gem positions
 * @param maze maze dimensions, cells, and loophole pairs
 */
public record GameStateDto(
        String gameId,
        GameStatus status,
        String level,
        int turn,
        int lives,
        int gemsCollected,
        Position hero,
        List<Position> enemies,
        List<Position> gems,
        MazeDto maze
) {
    /**
     * Nested maze representation expected by the Angular client.
     *
     * @param width grid width in cells
     * @param height grid height in cells
     * @param cells 2D cell grid
     * @param loopholePairs paired loophole positions
     */
    public record MazeDto(
            int width,
            int height,
            Cell[][] cells,
            List<List<Position>> loopholePairs
    ) {
    }
}
