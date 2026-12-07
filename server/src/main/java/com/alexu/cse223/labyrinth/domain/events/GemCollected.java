package com.alexu.cse223.labyrinth.domain.events;

/**
 * Event emitted when the hero collects a gem.
 *
 * @param gems the updated total number of collected gems
 * @param livesLeft the remaining number of lives after collection
 */
public record GemCollected(int gems, int livesLeft) implements GameEvent {}
