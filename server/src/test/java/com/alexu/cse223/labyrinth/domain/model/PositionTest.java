package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void storesCoordinates() {
        Position position = new Position(3, -2);

        assertEquals(3, position.x());
        assertEquals(-2, position.y());
    }

    @Test
    void equalityAndHashCodeAreValueBased() {
        Position first = new Position(1, 2);
        Position second = new Position(1, 2);
        Position different = new Position(2, 1);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }

    @Test
    void worksAsMapKey() {
        Map<Position, String> map = new HashMap<>();
        map.put(new Position(1, 2), "value");

        assertEquals("value", map.get(new Position(1, 2)));
        assertNull(map.get(new Position(2, 1)));
    }
}
