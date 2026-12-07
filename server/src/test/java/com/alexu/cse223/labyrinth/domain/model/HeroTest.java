package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroTest {

    private static final Position START = new Position(1, 2);

    @Test
    void initializesAtStartPositionWithDefaultLives() {
        Hero hero = new Hero(START);

        assertEquals(START, hero.position());
        assertEquals(Hero.INITIAL_LIVES, hero.lives());
        assertEquals(3, hero.lives());
        assertEquals(0, hero.gemsCollected());
    }

    @Test
    void rejectsNullStartPosition() {
        assertThrows(NullPointerException.class, () -> new Hero(null));
    }

    @Test
    void moveToUpdatesPosition() {
        Hero hero = new Hero(START);
        Position target = new Position(4, 5);

        hero.moveTo(target);

        assertEquals(target, hero.position());
    }

    @Test
    void moveToRejectsNullAndKeepsCurrentPosition() {
        Hero hero = new Hero(START);

        assertThrows(NullPointerException.class, () -> hero.moveTo(null));
        assertEquals(START, hero.position());
    }

    @Test
    void loseLifeDecrementsLivesAndNeverGoesBelowZero() {
        Hero hero = new Hero(START);

        hero.loseLife();
        assertEquals(2, hero.lives());

        hero.loseLife();
        assertEquals(1, hero.lives());

        hero.loseLife();
        assertEquals(0, hero.lives());

        hero.loseLife();
        assertEquals(0, hero.lives());
    }

    @Test
    void collectGemIncrementsGemsAndCapsLivesAtFive() {
        Hero hero = new Hero(START);

        hero.collectGem();
        assertEquals(1, hero.gemsCollected());
        assertEquals(4, hero.lives());

        hero.collectGem();
        assertEquals(2, hero.gemsCollected());
        assertEquals(5, hero.lives());

        hero.collectGem();
        assertEquals(3, hero.gemsCollected());
        assertEquals(5, hero.lives());
    }
}
