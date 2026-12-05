package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GemTest {

    @Test
    void equalityIsBasedOnPosition() {
        Gem first = new Gem(new Position(1, 2));
        Gem second = new Gem(new Position(1, 2));
        Gem different = new Gem(new Position(2, 1));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
