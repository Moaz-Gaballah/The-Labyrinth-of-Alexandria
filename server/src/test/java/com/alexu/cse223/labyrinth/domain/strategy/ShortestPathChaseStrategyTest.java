package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortestPathChaseStrategyTest {

    private final ShortestPathChaseStrategy strategy = new ShortestPathChaseStrategy();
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

    private static MovementContext context(Position hero, Set<Position> walls,
                                           Set<Position> occupied, RandomSource random) {
        return new MovementContext(gridMaze(9, walls), hero, occupied, random);
    }

    private static Enemy enemyAt(Position position) {
        return () -> position;
    }

    @Test
    void levelIdIsHard() {
        assertEquals("HARD", strategy.levelId());
    }

    @Test
    void takesTheDirectRouteWhenTheWayIsOpen() {
        MovementContext context = context(new Position(2, 5), Set.of(), Set.of(), alwaysPick(0));

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void stepsOntoTheHeroWhenAdjacent() {
        MovementContext context = context(new Position(2, 3), Set.of(), Set.of(), alwaysPick(0));

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void goesAroundAWall() {
        Set<Position> wall = Set.of(new Position(3, 0), new Position(3, 1),
                new Position(3, 2), new Position(3, 3));
        MovementContext context = context(new Position(4, 2), wall, Set.of(), alwaysPick(0));

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void routesAroundOtherEnemies() {
        Set<Position> occupied = Set.of(new Position(2, 3));
        MovementContext context = context(new Position(2, 5), Set.of(), occupied, alwaysPick(0));

        Position next = strategy.nextMove(enemyAt(center), context);

        assertTrue(Set.of(new Position(1, 2), new Position(3, 2)).contains(next));
    }

    @Test
    void movesRandomlyWhenTheHeroCannotBeReached() {
        Set<Position> cage = Set.of(new Position(6, 5), new Position(6, 7),
                new Position(5, 6), new Position(7, 6));
        MovementContext context = context(new Position(6, 6), cage, Set.of(), alwaysPick(2));

        assertEquals(new Position(1, 2), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void staysInPlaceWhenBlocked() {
        Set<Position> walls = Set.of(new Position(2, 1), new Position(2, 3),
                new Position(1, 2), new Position(3, 2));
        MovementContext context = context(new Position(2, 0), walls, Set.of(), alwaysPick(0));

        assertEquals(center, strategy.nextMove(enemyAt(center), context));
    }
}