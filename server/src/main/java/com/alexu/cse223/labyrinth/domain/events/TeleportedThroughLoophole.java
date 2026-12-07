package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Event emitted when the hero teleports through a loophole.
 *
 * @param from the loophole entry position
 * @param to the destination position after teleportation
 */
public record TeleportedThroughLoophole(Position from, Position to) implements GameEvent {}
