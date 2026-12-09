package com.alexu.cse223.labyrinth.api.dto;

import com.alexu.cse223.labyrinth.domain.model.Direction;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for executing one hero turn ({@code POST /api/games/{id}/moves}).
 *
 * @param direction movement direction; must not be {@code null}
 */
public record MoveRequest(
        @NotNull(message = "direction must not be null") Direction direction
) {
}
