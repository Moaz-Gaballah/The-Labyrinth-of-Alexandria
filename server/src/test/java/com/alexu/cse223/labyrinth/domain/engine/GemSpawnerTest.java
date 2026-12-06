package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Guardian;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GemSpawnerTest {

    @Test
    void spawnsGemsOnUnoccupiedFloorCellsUpToMaxGems() {
        Cell[][] grid = {
                {Cell.ENTRANCE, Cell.FLOOR, Cell.FLOOR},
                {Cell.FLOOR, Cell.FLOOR, Cell.EXIT}
        };
        Maze maze = new Maze(grid, Map.of());
        Hero hero = new Hero(new Position(1, 0));
        Guardian enemy = new Guardian(new Position(2, 0));
        GameState state = new GameState(maze, hero, List.of(enemy), Instant.EPOCH);

        GemSpawner spawner = new GemSpawner(1.0, 2);
        RandomSource random = new SeededRandomSource(42L);

        for (int i = 0; i < 5; i++) {
            spawner.spawn(state, random);
        }

        assertEquals(2, state.gems().size());
        Set<Position> gemPositions = state.gems().stream()
                .map(Gem::position)
                .collect(Collectors.toSet());
        assertFalse(gemPositions.contains(hero.position()));
        assertFalse(gemPositions.contains(enemy.position()));
        assertTrue(Set.of(new Position(0, 1), new Position(1, 1)).containsAll(gemPositions));
    }

    @Test
    void doesNotSpawnWhenProbabilityRollFails() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.FLOOR, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        GameState state = new GameState(maze, new Hero(new Position(0, 0)), List.of(), Instant.EPOCH);
        GemSpawner spawner = new GemSpawner(0.2, 3);
        RandomSource fixed = new RandomSource() {
            @Override public int nextInt(int bound) { return 0; }
            @Override public double nextDouble() { return 0.5; }
        };

        spawner.spawn(state, fixed);

        assertTrue(state.gems().isEmpty());
    }

    @Test
    void doesNotSpawnWhenNoUnoccupiedFloorCellsRemain() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.FLOOR, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        Hero hero = new Hero(new Position(1, 0));
        GameState state = new GameState(maze, hero, List.of(), Instant.EPOCH);
        GemSpawner spawner = new GemSpawner(1.0, 3);

        spawner.spawn(state, new SeededRandomSource(1L));

        assertTrue(state.gems().isEmpty());
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new GemSpawner(-0.1, 1));
        assertThrows(IllegalArgumentException.class, () -> new GemSpawner(1.1, 1));
        assertThrows(IllegalArgumentException.class, () -> new GemSpawner(Double.NaN, 1));
        assertThrows(IllegalArgumentException.class, () -> new GemSpawner(0.5, -1));
    }
}
