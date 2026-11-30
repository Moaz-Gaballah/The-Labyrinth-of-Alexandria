package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;

public final class Compass {
    private Compass() {}
    public static Position nearestExit(Position from, List<Position> exits) { throw new UnsupportedOperationException(); }
    public static double bearing(Position from, Position to) { throw new UnsupportedOperationException(); }
}
