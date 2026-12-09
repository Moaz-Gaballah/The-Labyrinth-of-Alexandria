package com.alexu.cse223.labyrinth.api.dto;

import java.util.Map;

/**
 * REST DTO representing a single domain event emitted during a turn, matching the Angular
 * client's {@code DomainEventDto} contract.
 *
 * @param type event class/type name (e.g. {@code "HeroMoved"}, {@code "LifeLost"})
 * @param payload event-specific fields
 */
public record DomainEventDto(
        String type,
        Map<String, Object> payload
) {
}
