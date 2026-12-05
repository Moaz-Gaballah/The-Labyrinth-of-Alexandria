package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * REST DTO matching the Angular client's {@code HudData} contract.
 *
 * @param status current game status
 * @param lives remaining hero lives
 * @param maxLives maximum hero lives
 * @param position current hero position
 * @param turn current turn number
 * @param bearingDegrees bearing to nearest exit in degrees (0 = up, clockwise)
 * @param gemsCollected gems collected so far
 * @param level active difficulty level identifier
 */
public record HudDto(
        GameStatus status,
        int lives,
        int maxLives,
        Position position,
        int turn,
        double bearingDegrees,
        int gemsCollected,
        String level
) {
}
