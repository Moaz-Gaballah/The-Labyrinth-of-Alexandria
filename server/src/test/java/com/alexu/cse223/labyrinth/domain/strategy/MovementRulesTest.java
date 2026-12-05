package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementRulesTest {

    private static final RandomSource NO_RANDOM = new RandomSource() {
        @Override public int nextInt(int bound) { return 0; }
        @Override public double nextDouble() { return 0.0; }
    };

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

    private static MovementContext context(Set<Position> walls, Set<Position> occupied) {
        return new MovementContext(gridMaze(5, walls), new Position(4, 4), occupied, NO_RANDOM);
    }

    @Test
    void openCellHasFourNeighboursInFixedOrder() {
        List<Position> moves = MovementRules.legalMoves(center, context(Set.of(), Set.of()));

        assertEquals(List.of(new Position(2, 1), new Position(2, 3),
                new Position(1, 2), new Position(3, 2)), moves);
    }

    @Test
    void wallsAreExcluded() {
        Set<Position> walls = Set.of(new Position(2, 1));

        List<Position> moves = MovementRules.legalMoves(center, context(walls, Set.of()));

        assertEquals(List.of(new Position(2, 3), new Position(1, 2), new Position(3, 2)), moves);
    }

    @Test
    void cellsOutsideTheGridAreExcluded() {
        List<Position> moves = MovementRules.legalMoves(
                new Position(0, 0), context(Set.of(), Set.of()));

        assertEquals(List.of(new Position(0, 1), new Position(1, 0)), moves);
    }

    @Test
    void cellsOccupiedByOtherEnemiesAreExcluded() {
        Set<Position> occupied = Set.of(new Position(2, 3));

        List<Position> moves = MovementRules.legalMoves(center, context(Set.of(), occupied));

        assertEquals(List.of(new Position(2, 1), new Position(1, 2), new Position(3, 2)), moves);
    }

    @Test
    void fullyBlockedEnemyHasNoMoves() {
        Set<Position> walls = Set.of(new Position(2, 1), new Position(2, 3),
                new Position(1, 2), new Position(3, 2));

        assertTrue(MovementRules.legalMoves(center, context(walls, Set.of())).isEmpty());
    }

    @Test
    void heroCellIsStillALegalMove() {
        MovementContext heroNextDoor = new MovementContext(
                gridMaze(5, Set.of()), new Position(2, 1), Set.of(), NO_RANDOM);

        List<Position> moves = MovementRules.legalMoves(center, heroNextDoor);

        assertTrue(moves.contains(new Position(2, 1)));
    }
}