package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeededRandomSourceTest {

    @Test
    void sameSeedProducesIdenticalSequence() {
        SeededRandomSource first = new SeededRandomSource(42L);
        SeededRandomSource second = new SeededRandomSource(42L);

        for (int i = 0; i < 100; i++) {
            assertEquals(first.nextInt(1_000), second.nextInt(1_000));
            assertEquals(first.nextDouble(), second.nextDouble(), 0.0);
        }
    }

    @Test
    void differentSeedsProduceDifferentSequences() {
        SeededRandomSource first = new SeededRandomSource(1L);
        SeededRandomSource second = new SeededRandomSource(2L);

        boolean foundDifference = false;
        for (int i = 0; i < 20 && !foundDifference; i++) {
            foundDifference = first.nextInt(1_000_000) != second.nextInt(1_000_000);
        }

        assertTrue(foundDifference);
    }

    @Test
    void nextIntStaysWithinBoundAndRejectsInvalidBounds() {
        SeededRandomSource random = new SeededRandomSource(7L);

        for (int i = 0; i < 1_000; i++) {
            int value = random.nextInt(10);
            assertTrue(value >= 0 && value < 10);
        }

        assertThrows(IllegalArgumentException.class, () -> random.nextInt(0));
        assertThrows(IllegalArgumentException.class, () -> random.nextInt(-1));
    }

    @Test
    void nextDoubleStaysWithinUnitInterval() {
        SeededRandomSource random = new SeededRandomSource(7L);

        for (int i = 0; i < 1_000; i++) {
            double value = random.nextDouble();
            assertTrue(value >= 0.0 && value < 1.0);
        }
    }
}
