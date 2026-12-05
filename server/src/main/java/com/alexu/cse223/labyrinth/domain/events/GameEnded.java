package com.alexu.cse223.labyrinth.domain.events;

/**
 * Event emitted when a game session concludes.
 *
 * @param won {@code true} if the player won the game, {@code false} otherwise
 * @param turns the total number of turns taken
 */
public record GameEnded(boolean won, int turns) implements GameEvent {}
