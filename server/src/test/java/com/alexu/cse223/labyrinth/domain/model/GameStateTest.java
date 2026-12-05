package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private static final Instant STARTED_AT = Instant.parse("2026-01-01T00:00:00Z");

    private static Maze maze() {
        return new Maze(new Cell[][]{
                {WALL, WALL, WALL, WALL},
                {WALL, ENTRANCE, FLOOR, WALL},
                {WALL, FLOOR, EXIT, WALL},
                {WALL, WALL, WALL, WALL}
        }, Map.of());
    }

    private static GameState newState(List<MovableEnemy> enemies) {
        Maze maze = maze();
        return new GameState(maze, new Hero(maze.entrance()), enemies, STARTED_AT);
    }

    private static GameState newState() {
        return newState(List.of());
    }

    @Test
    void initializesInProgressAtTurnZeroWithNoGems() {
        Maze maze = maze();
        Hero hero = new Hero(maze.entrance());
        GameState state = new GameState(maze, hero, List.of(), STARTED_AT);

        assertSame(maze, state.maze());
        assertSame(hero, state.hero());
        assertEquals(0, state.turn());
        assertEquals(GameStatus.IN_PROGRESS, state.status());
        assertTrue(state.gems().isEmpty());
        assertTrue(state.enemies().isEmpty());
    }

    @Test
    void nextTurnIncrementsTurnCounter() {
        GameState state = newState();

        state.nextTurn();
        assertEquals(1, state.turn());

        state.nextTurn();
        assertEquals(2, state.turn());
    }

    @Test
    void addAndRemoveGemAtUpdatesGemSet() {
        GameState state = newState();
        Position position = new Position(2, 1);
        Gem gem = new Gem(position);

        state.addGem(gem);
        assertEquals(1, state.gems().size());
        assertTrue(state.gems().contains(gem));

        assertTrue(state.removeGemAt(position));
        assertTrue(state.gems().isEmpty());
        assertFalse(state.removeGemAt(position));
    }

    @Test
    void gemOperationsRejectNullArguments() {
        GameState state = newState();

        assertThrows(NullPointerException.class, () -> state.addGem(null));
        assertThrows(NullPointerException.class, () -> state.removeGemAt(null));
    }

    @Test
    void finishUpdatesGameStatus() {
        GameState state = newState();

        state.finish(GameStatus.WON);
        assertEquals(GameStatus.WON, state.status());
    }

    @Test
    void finishRejectsInProgressAndNull() {
        GameState state = newState();

        assertThrows(IllegalArgumentException.class, () -> state.finish(GameStatus.IN_PROGRESS));
        assertThrows(NullPointerException.class, () -> state.finish(null));
        assertEquals(GameStatus.IN_PROGRESS, state.status());
    }

    @Test
    void elapsedReturnsNonNegativeDuration() {
        GameState state = newState();

        assertEquals(Duration.ofSeconds(90), state.elapsed(STARTED_AT.plusSeconds(90)));
        assertEquals(Duration.ZERO, state.elapsed(STARTED_AT));
        assertEquals(Duration.ZERO, state.elapsed(STARTED_AT.minusSeconds(10)));
        assertThrows(NullPointerException.class, () -> state.elapsed(null));
    }

    @Test
    void enemiesAreDefensivelyCopiedAndUnmodifiable() {
        List<MovableEnemy> enemies = new ArrayList<>();
        enemies.add(new Guardian(new Position(2, 1)));
        GameState state = newState(enemies);

        enemies.add(new Guardian(new Position(1, 2)));

        assertEquals(1, state.enemies().size());
        assertThrows(UnsupportedOperationException.class,
                () -> state.enemies().add(new Guardian(new Position(1, 2))));
    }

    @Test
    void gemsViewIsUnmodifiable() {
        GameState state = newState();

        assertThrows(UnsupportedOperationException.class,
                () -> state.gems().add(new Gem(new Position(2, 1))));
    }

    @Test
    void constructorRejectsNullArguments() {
        Maze maze = maze();
        Hero hero = new Hero(maze.entrance());
        List<MovableEnemy> withNull = new ArrayList<>();
        withNull.add(null);

        assertThrows(NullPointerException.class,
                () -> new GameState(null, hero, List.of(), STARTED_AT));
        assertThrows(NullPointerException.class,
                () -> new GameState(maze, null, List.of(), STARTED_AT));
        assertThrows(NullPointerException.class,
                () -> new GameState(maze, hero, null, STARTED_AT));
        assertThrows(NullPointerException.class,
                () -> new GameState(maze, hero, List.of(), null));
        assertThrows(NullPointerException.class,
                () -> new GameState(maze, hero, withNull, STARTED_AT));
    }
}
