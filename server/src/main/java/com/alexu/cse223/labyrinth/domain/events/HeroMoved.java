package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Event emitted when the hero moves to a new position.
 *
 * @param from the hero's previous position
 * @param to the hero's new position
 * @param turn the turn number on which the move occurred
 */
public record HeroMoved(Position from, Position to, int turn) implements GameEvent {}
