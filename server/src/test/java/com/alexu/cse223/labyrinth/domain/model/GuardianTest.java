package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuardianTest {

    @Test
    void createsGuardianAtStartPosition() {
        Position start = new Position(3, 4);

        Guardian guardian = new Guardian(start);

        assertEquals(start, guardian.position());
    }

    @Test
    void moveToUpdatesPosition() {
        Guardian guardian = new Guardian(new Position(0, 0));
        Position target = new Position(1, 2);

        guardian.moveTo(target);

        assertEquals(target, guardian.position());
    }

    @Test
    void rejectsNullPositions() {
        assertThrows(NullPointerException.class, () -> new Guardian(null));

        Guardian guardian = new Guardian(new Position(0, 0));
        assertThrows(NullPointerException.class, () -> guardian.moveTo(null));
        assertEquals(new Position(0, 0), guardian.position());
    }
}
