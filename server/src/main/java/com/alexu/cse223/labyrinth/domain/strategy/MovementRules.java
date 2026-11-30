package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;

public final class MovementRules {
    private MovementRules() {}
    public static List<Position> legalMoves(Position from, MovementContext context) { throw new UnsupportedOperationException(); }
}
