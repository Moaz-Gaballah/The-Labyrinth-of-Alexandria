package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

/**
 * REST DTO matching the Angular client's {@code GameStateDto} contract.
 *
 * @param gameId unique game session identifier
 * @param status current game status ({@code "PLAYING"}, {@code "WON"}, or {@code "LOST"})
 * @param level active difficulty level identifier
 * @param turn current turn number
 * @param lives remaining lives
 * @param gemsCollected gems collected so far
 * @param hero current hero position
 * @param enemies current enemy positions
 * @param gems active gem positions
 * @param maze maze dimensions, cells, and loophole pairs
 * @param maxLives maximum hero lives allowed
 * @param score final score summary when the game has ended, or {@code null} while playing
 */
public record GameStateDto(
        String gameId,
        String status,
        String level,
        int turn,
        int lives,
        int gemsCollected,
        Position hero,
        List<Position> enemies,
        List<Position> gems,
        MazeDto maze,
        int maxLives,
        ScoreDto score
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

    /**
     * End-of-game score summary expected by the Angular client.
     *
     * @param gemsCollected total gems collected
     * @param turns total turns taken
     * @param livesRemaining lives left at game end
     * @param elapsedSeconds total elapsed seconds
     */
    public record ScoreDto(
            int gemsCollected,
            int turns,
            int livesRemaining,
            long elapsedSeconds
    ) {
    }
}
