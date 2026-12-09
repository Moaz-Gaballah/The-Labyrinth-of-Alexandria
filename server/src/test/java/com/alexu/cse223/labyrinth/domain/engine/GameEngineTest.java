package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.EventLog;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Guardian;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.MovementContext;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private static final EnemyMovementStrategy STAY_IN_PLACE = new EnemyMovementStrategy() {
        @Override public String levelId() { return "TEST"; }
        @Override public Position nextMove(Enemy enemy, MovementContext context) {
            return enemy.position();
        }
    };

    private static GameEngine newEngine(EnemyMovementStrategy strategy, GemSpawner spawner, EventBus bus) {
        return new GameEngine(strategy, new SeededRandomSource(1L), spawner, bus);
    }

    @Test
    void heroMovesToValidFloorCellAndAdvancesTurn() {
        Cell[][] grid = {
                {Cell.ENTRANCE, Cell.FLOOR},
                {Cell.FLOOR, Cell.EXIT}
        };
        Maze maze = new Maze(grid, Map.of());
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);
        engine.move(state, Direction.LEFT);
        engine.move(state, Direction.DOWN);
        engine.move(state, Direction.UP);

        assertEquals(new Position(0, 0), state.hero().position());
        assertEquals(4, state.turn());
        List<GameEvent> events = log.drain();
        assertEquals(4, events.size());
        assertEquals(new HeroMoved(new Position(0, 0), new Position(1, 0), 1), events.get(0));
        assertEquals(new HeroMoved(new Position(0, 1), new Position(0, 0), 4), events.get(3));
    }

    @Test
    void movingIntoWallOrOutOfBoundsThrowsIllegalMoveException() {
        Cell[][] grid = {
                {Cell.ENTRANCE, Cell.WALL, Cell.EXIT}
        };
        Maze maze = new Maze(grid, Map.of());
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        assertThrows(IllegalMoveException.class, () -> engine.move(state, Direction.RIGHT));
        assertThrows(IllegalMoveException.class, () -> engine.move(state, Direction.LEFT));
        assertThrows(IllegalMoveException.class, () -> engine.move(state, Direction.UP));
        assertThrows(IllegalMoveException.class, () -> engine.move(state, Direction.DOWN));

        assertEquals(new Position(0, 0), state.hero().position());
        assertEquals(0, state.turn());
        assertTrue(log.drain().isEmpty());
    }

    @Test
    void movingAfterGameEndedThrowsGameOverException() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        GameState wonState = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        wonState.finish(GameStatus.WON);

        GameState lostState = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        lostState.finish(GameStatus.LOST);

        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), new EventBus());

        assertThrows(GameOverException.class, () -> engine.move(wonState, Direction.RIGHT));
        assertThrows(GameOverException.class, () -> engine.move(lostState, Direction.RIGHT));
        assertEquals(0, wonState.turn());
        assertEquals(0, lostState.turn());
    }

    @Test
    void steppingIntoWellCostsOneLifeAndReturnsHeroToEntrance() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.WELL, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);

        assertEquals(GameStatus.IN_PROGRESS, state.status());
        assertEquals(Hero.INITIAL_LIVES - 1, state.hero().lives());
        assertEquals(maze.entrance(), state.hero().position());
        assertEquals(1, state.turn());
        assertEquals(
                List.of(
                        new HeroMoved(new Position(0, 0), new Position(1, 0), 1),
                        new LifeLost(new Position(0, 0), 2)),
                log.drain());
    }

    @Test
    void steppingIntoLoopholeTeleportsWithoutRetriggeringPartner() {
        Position portalA = new Position(1, 0);
        Position portalB = new Position(3, 0);
        Cell[][] grid = {{Cell.ENTRANCE, Cell.LOOPHOLE, Cell.WALL, Cell.LOOPHOLE, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of(portalA, portalB, portalB, portalA));
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);

        assertEquals(portalB, state.hero().position());
        assertEquals(
                List.of(
                        new HeroMoved(new Position(0, 0), portalA, 1),
                        new TeleportedThroughLoophole(portalA, portalB)),
                log.drain());
    }

    @Test
    void collectingGemGrantsLifeUpToFiveCap() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.FLOOR, Cell.FLOOR, Cell.FLOOR, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(), Instant.EPOCH);
        state.addGem(new Gem(new Position(1, 0)));
        state.addGem(new Gem(new Position(2, 0)));
        state.addGem(new Gem(new Position(3, 0)));

        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);
        assertEquals(4, state.hero().lives());
        assertEquals(1, state.hero().gemsCollected());

        engine.move(state, Direction.RIGHT);
        assertEquals(5, state.hero().lives());
        assertEquals(2, state.hero().gemsCollected());

        engine.move(state, Direction.RIGHT);
        assertEquals(Hero.MAX_LIVES, state.hero().lives());
        assertEquals(3, state.hero().gemsCollected());
        assertTrue(state.gems().isEmpty());

        List<GameEvent> events = log.drain();
        assertTrue(events.contains(new GemCollected(1, 4)));
        assertTrue(events.contains(new GemCollected(2, 5)));
        assertTrue(events.contains(new GemCollected(3, 5)));
    }

    @Test
    void reachingExitMarksGameAsWon() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.EXIT, Cell.FLOOR}};
        Maze maze = new Maze(grid, Map.of());
        Guardian enemy = new Guardian(new Position(2, 0));
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(enemy), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        EnemyMovementStrategy stepLeft = new EnemyMovementStrategy() {
            @Override public String levelId() { return "STEP_LEFT"; }
            @Override public Position nextMove(Enemy e, MovementContext ctx) {
                return new Position(e.position().x() - 1, e.position().y());
            }
        };
        GameEngine engine = newEngine(stepLeft, new GemSpawner(1.0, 3), bus);

        engine.move(state, Direction.RIGHT);

        assertEquals(GameStatus.WON, state.status());
        assertEquals(new Position(1, 0), state.hero().position());
        assertEquals(new Position(2, 0), enemy.position());
        assertTrue(state.gems().isEmpty());
        assertEquals(
                List.of(
                        new HeroMoved(new Position(0, 0), new Position(1, 0), 1),
                        new GameEnded(true, 1)),
                log.drain());
    }

    @Test
    void losingLastLifeMarksGameAsLost() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.WELL, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        Hero hero = new Hero(maze.entrance());
        hero.loseLife();
        hero.loseLife();
        assertEquals(1, hero.lives());

        GameState state = new GameState(maze, hero, List.of(), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);

        assertEquals(GameStatus.LOST, state.status());
        assertEquals(0, state.hero().lives());
        assertEquals(
                List.of(
                        new HeroMoved(new Position(0, 0), new Position(1, 0), 1),
                        new LifeLost(new Position(0, 0), 0),
                        new GameEnded(false, 1)),
                log.drain());
    }

    @Test
    void enemyCatchingHeroCostsLifeAndRespawnsHero() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.FLOOR, Cell.FLOOR, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        Guardian enemy = new Guardian(new Position(2, 0));
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(enemy), Instant.EPOCH);
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        EnemyMovementStrategy stepLeft = new EnemyMovementStrategy() {
            @Override public String levelId() { return "STEP_LEFT"; }
            @Override public Position nextMove(Enemy e, MovementContext ctx) {
                return new Position(e.position().x() - 1, e.position().y());
            }
        };
        GameEngine engine = newEngine(stepLeft, new GemSpawner(0.0, 0), bus);

        engine.move(state, Direction.RIGHT);

        assertFalse(new Position(1, 0).equals(enemy.position()));
        assertEquals(maze.entrance(), state.hero().position());
        assertEquals(Hero.INITIAL_LIVES - 1, state.hero().lives());
        assertFalse(log.drain().stream().noneMatch(LifeLost.class::isInstance));
    }

    @Test
    void heroSteppingOntoEnemyCostsLife() {
        Cell[][] grid = {{Cell.ENTRANCE, Cell.FLOOR, Cell.EXIT}};
        Maze maze = new Maze(grid, Map.of());
        Guardian enemy = new Guardian(new Position(1, 0));
        GameState state = new GameState(maze, new Hero(maze.entrance()), List.of(enemy), Instant.EPOCH);
        GameEngine engine = newEngine(STAY_IN_PLACE, new GemSpawner(0.0, 0), new EventBus());

        engine.move(state, Direction.RIGHT);

        assertEquals(Hero.INITIAL_LIVES - 1, state.hero().lives());
        assertEquals(maze.entrance(), state.hero().position());
    }
}
