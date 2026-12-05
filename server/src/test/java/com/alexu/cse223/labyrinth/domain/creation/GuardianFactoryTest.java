package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Guardian;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuardianFactoryTest {

    @Test
    void createsGuardianAtStartPosition() {
        Position start = new Position(3, 4);
        EnemyFactory factory = new GuardianFactory();

        MovableEnemy enemy = factory.create(start);

        assertInstanceOf(Guardian.class, enemy);
        assertEquals(start, enemy.position());
    }

    @Test
    void createsIndependentGuardians() {
        EnemyFactory factory = new GuardianFactory();
        Position firstStart = new Position(0, 0);
        Position secondStart = new Position(2, 3);

        MovableEnemy first = factory.create(firstStart);
        MovableEnemy second = factory.create(secondStart);
        first.moveTo(new Position(1, 1));

        assertNotSame(first, second);
        assertEquals(new Position(1, 1), first.position());
        assertEquals(secondStart, second.position());
    }

    @Test
    void rejectsNullStartPosition() {
        EnemyFactory factory = new GuardianFactory();

        assertThrows(NullPointerException.class, () -> factory.create(null));
    }
}
