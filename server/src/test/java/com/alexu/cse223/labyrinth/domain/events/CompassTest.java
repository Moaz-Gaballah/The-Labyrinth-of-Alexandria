package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompassTest {

    private static final double DELTA = 0.0001;
    private final Position center = new Position(5, 5);

    @Test
    void nearestExitPicksTheClosestOne() {
        List<Position> exits = List.of(new Position(9, 9), new Position(6, 5), new Position(0, 0));

        assertEquals(new Position(6, 5), Compass.nearestExit(center, exits));
    }

    @Test
    void nearestExitPicksFirstWhenTied() {
        Position first = new Position(5, 3);
        Position second = new Position(5, 7);

        assertEquals(first, Compass.nearestExit(center, List.of(first, second)));
    }

    @Test
    void nearestExitRejectsEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> Compass.nearestExit(center, List.of()));
    }

    @Test
    void bearingNorthIsZero() {
        assertEquals(0.0, Compass.bearing(center, new Position(5, 2)), DELTA);
    }

    @Test
    void bearingEastIs90() {
        assertEquals(90.0, Compass.bearing(center, new Position(8, 5)), DELTA);
    }

    @Test
    void bearingSouthIs180() {
        assertEquals(180.0, Compass.bearing(center, new Position(5, 9)), DELTA);
    }

    @Test
    void bearingWestIs270() {
        assertEquals(270.0, Compass.bearing(center, new Position(1, 5)), DELTA);
    }

    @Test
    void bearingNorthEastIs45() {
        assertEquals(45.0, Compass.bearing(center, new Position(8, 2)), DELTA);
    }

    @Test
    void bearingToSamePositionIsZero() {
        assertEquals(0.0, Compass.bearing(center, center), DELTA);
    }
}