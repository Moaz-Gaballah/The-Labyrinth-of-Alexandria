package com.alexu.cse223.labyrinth.domain.events;

public record GameEnded(boolean won, int turns) implements GameEvent {}
