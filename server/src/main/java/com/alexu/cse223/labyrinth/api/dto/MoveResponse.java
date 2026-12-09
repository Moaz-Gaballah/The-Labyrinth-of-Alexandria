package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * Response payload for {@code POST /api/games/{id}/moves}, matching the Angular client's
 * {@code MoveResponse} contract.
 *
 * @param state updated {@link GameStateDto} after the turn
 * @param events domain events emitted during the turn
 */
public record MoveResponse(
        GameStateDto state,
        List<DomainEventDto> events
) {
}
