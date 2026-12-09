package com.alexu.cse223.labyrinth.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for starting a new game session ({@code POST /api/games}).
 *
 * @param playerName non-blank player display name
 * @param mazeId non-blank identifier of the maze to load
 * @param level non-blank difficulty level identifier
 * @param seed optional RNG seed for deterministic replay; may be {@code null}
 */
public record CreateGameRequest(
        @NotBlank(message = "playerName must not be blank") String playerName,
        @NotBlank(message = "mazeId must not be blank") String mazeId,
        @NotBlank(message = "level must not be blank") String level,
        Long seed
) {
}
