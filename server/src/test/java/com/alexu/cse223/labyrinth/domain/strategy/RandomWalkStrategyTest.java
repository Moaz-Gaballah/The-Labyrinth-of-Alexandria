package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomWalkStrategyTest {

    private final RandomWalkStrategy strategy = new RandomWalkStrategy();
    private final Position center = new Position(2, 2);

    private static MazeView gridMaze(int size, Set<Position> walls) {
        return new MazeView() {
            @Override public boolean isEnemyWalkable(Position p) {
                return p.x() >= 0 && p.y() >= 0 && p.x() < size && p.y() < size
                        && !walls.contains(p);
            }
            @Override public List<Position> floorCells() { return List.of(); }
            @Override public Position entrance() { return new Position(0, 0); }
            @Override public List<Position> exits() { return List.of(); }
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

    private static MovementContext context(Set<Position> walls, Set<Position> occupied,
                                           RandomSource random) {
        return new MovementContext(gridMaze(5, walls), new Position(4, 4), occupied, random);
    }

    private static Enemy enemyAt(Position position) {
        return () -> position;
    }

    @Test
    void levelIdIsEasy() {
        assertEquals("EASY", strategy.levelId());
    }

    @Test
    void movesToTheCellChosenByTheRandomSource() {
        MovementContext context = context(Set.of(), Set.of(), alwaysPick(2));

        Position next = strategy.nextMove(enemyAt(center), context);

        assertEquals(new Position(1, 2), next);
    }

    @Test
    void staysInPlaceWhenBlocked() {
        Set<Position> walls = Set.of(new Position(2, 1), new Position(2, 3),
                new Position(1, 2), new Position(3, 2));
        MovementContext context = context(walls, Set.of(), alwaysPick(0));

        Position next = strategy.nextMove(enemyAt(center), context);

        assertEquals(center, next);
    }

    @Test
    void neverMovesIntoWallsOrOccupiedCells() {
        Set<Position> walls = Set.of(new Position(2, 1));
        Set<Position> occupied = Set.of(new Position(2, 3));
        Set<Position> allowed = Set.of(new Position(1, 2), new Position(3, 2));
        MovementContext context = context(walls, occupied, seeded(42));

        for (int i = 0; i < 100; i++) {
            assertTrue(allowed.contains(strategy.nextMove(enemyAt(center), context)));
        }
    }
}