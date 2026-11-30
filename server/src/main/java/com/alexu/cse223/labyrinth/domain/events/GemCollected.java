package com.alexu.cse223.labyrinth.domain.events;

public record GemCollected(int gems, int livesLeft) implements GameEvent {}
