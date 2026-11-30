package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

public record HudState(int lives, Position position, int turn,
                       int gems, String levelId, double bearing) {}
