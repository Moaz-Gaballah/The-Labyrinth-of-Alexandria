package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Event emitted when the hero loses a life and respawns.
 *
 * @param respawn the position where the hero respawns
 * @param livesLeft the remaining number of lives
 */
public record LifeLost(Position respawn, int livesLeft) implements GameEvent {}
