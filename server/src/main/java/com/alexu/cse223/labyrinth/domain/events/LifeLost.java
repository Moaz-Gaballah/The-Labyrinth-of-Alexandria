package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

public record LifeLost(Position respawn, int livesLeft) implements GameEvent {}
