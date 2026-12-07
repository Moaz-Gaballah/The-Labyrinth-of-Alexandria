package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnemyPlacerTest {

    private static final Position ENTRANCE = new Position(0, 0);
    private static final Position EXIT = new Position(9, 0);

    private final EnemyPlacer placer = new EnemyPlacer();

    private static List<Position> row(int length) {
        List<Position> cells = new ArrayList<>();
        for (int x = 0; x < length; x++) {
            cells.add(new Position(x, 0));
        }
        return cells;
    }

    private static MazeView maze(Set<Position> blocked) {
        List<Position> floor = row(10);
        return new MazeView() {
            @Override public boolean isEnemyWalkable(Position p) { return !blocked.contains(p); }
            @Override public List<Position> floorCells() { return floor; }
            @Override public Position entrance() { return ENTRANCE; }
            @Override public List<Position> exits() { return List.of(EXIT); }
        };
    }

    private static RandomSource alwaysPick(int index) {
        return new RandomSource() {
            @Override public int nextInt(int bound) { return index; }
            @Override public double nextDouble() { return 0.0; }
        };
    }

    private static RandomSource seeded(long seed) {
        Random random = new Random(seed);
        return new RandomSource() {
            @Override public int nextInt(int bound) { return random.nextInt(bound); }
            @Override public double nextDouble() { return random.nextDouble(); }
        };
    }

    @Test
    void choosesDistinctCellsAwayFromTheEntranceAndExit() {
        List<Position> chosen = placer.choosePositions(maze(Set.of()), 3, seeded(7));

        assertEquals(3, chosen.size());
        assertEquals(3, new HashSet<>(chosen).size());
        for (Position cell : chosen) {
            assertTrue(cell.x() >= 4);
            assertTrue(!cell.equals(EXIT));
        }
    }

    @Test
    void picksCellsUsingTheRandomSource() {
        List<Position> chosen = placer.choosePositions(maze(Set.of()), 3, alwaysPick(0));

        assertEquals(List.of(new Position(4, 0), new Position(5, 0), new Position(6, 0)), chosen);
    }

    @Test
    void sameSeedGivesTheSamePlacement() {
        List<Position> first = placer.choosePositions(maze(Set.of()), 3, seeded(5));
        List<Position> second = placer.choosePositions(maze(Set.of()), 3, seeded(5));

        assertEquals(first, second);
    }

    @Test
    void skipsCellsEnemiesCannotWalkOn() {
        Set<Position> blocked = Set.of(new Position(5, 0), new Position(6, 0));

        List<Position> chosen = placer.choosePositions(maze(blocked), 2, alwaysPick(0));

        assertEquals(List.of(new Position(4, 0), new Position(7, 0)), chosen);
    }

    @Test
    void zeroEnemiesGivesAnEmptyList() {
        assertTrue(placer.choosePositions(maze(Set.of()), 0, alwaysPick(0)).isEmpty());
    }

    @Test
    void rejectsANegativeCount() {
        assertThrows(IllegalArgumentException.class,
                () -> placer.choosePositions(maze(Set.of()), -1, alwaysPick(0)));
    }

    @Test
    void rejectsMoreEnemiesThanSuitableCells() {
        assertThrows(IllegalArgumentException.class,
                () -> placer.choosePositions(maze(Set.of()), 6, alwaysPick(0)));
    }
}