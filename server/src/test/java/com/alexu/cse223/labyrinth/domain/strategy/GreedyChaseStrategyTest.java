package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GreedyChaseStrategyTest {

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
                                           RandomSource random) {
        return new MovementContext(gridMaze(9, walls), hero, Set.of(), random);
    }

    private static Enemy enemyAt(Position position) {
        return () -> position;
    }

    @Test
    void levelIdIsMedium() {
        assertEquals("MEDIUM", new GreedyChaseStrategy().levelId());
    }

    @Test
    void chasesTheHeroInsideTheRadius() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        MovementContext context = context(new Position(2, 0), Set.of(), alwaysPick(1));

        assertEquals(new Position(2, 1), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void picksTheFirstMoveWhenDistancesTie() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(5);
        MovementContext context = context(new Position(4, 4), Set.of(), alwaysPick(3));

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void wandersWhenTheHeroIsOutsideTheRadius() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        MovementContext context = context(new Position(8, 8), Set.of(), alwaysPick(2));

        assertEquals(new Position(1, 2), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void stillChasesWhenTheHeroIsExactlyOnTheRadius() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        MovementContext context = context(new Position(2, 5), Set.of(), alwaysPick(0));

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void movesRandomlyWhenNoMoveGetsCloser() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        Set<Position> walls = Set.of(new Position(2, 1));
        MovementContext context = context(new Position(2, 0), walls, alwaysPick(1));

        assertEquals(new Position(1, 2), strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void staysInPlaceWhenBlocked() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        Set<Position> walls = Set.of(new Position(2, 1), new Position(2, 3),
                new Position(1, 2), new Position(3, 2));
        MovementContext context = context(new Position(2, 0), walls, alwaysPick(0));

        assertEquals(center, strategy.nextMove(enemyAt(center), context));
    }

    @Test
    void defaultRadiusIsFive() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy();

        assertEquals(new Position(2, 3), strategy.nextMove(enemyAt(center),
                context(new Position(2, 7), Set.of(), alwaysPick(0))));
        assertEquals(new Position(2, 1), strategy.nextMove(enemyAt(center),
                context(new Position(2, 8), Set.of(), alwaysPick(0))));
    }
}