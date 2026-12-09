package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.MovementContext;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Executes single-turn gameplay steps for a {@link GameState}, enforcing movement rules, cell
 * effects, enemy turns, gem spawning, and domain event publication.
 */
public class GameEngine {

    private final EnemyMovementStrategy strategy;
    private final RandomSource random;
    private final GemSpawner spawner;
    private final EventBus bus;

    /**
     * Creates a game engine configured with the given strategy, randomness source, gem spawner,
     * and event bus.
     *
     * @param strategy the enemy movement strategy for this session; must not be {@code null}
     * @param random the randomness source for enemy movement and gem spawning; must not be
     *     {@code null}
     * @param spawner the gem spawner invoked at the end of active turns; must not be {@code null}
     * @param bus the event bus receiving domain events; must not be {@code null}
     * @throws NullPointerException if any argument is {@code null}
     */
    public GameEngine(EnemyMovementStrategy strategy, RandomSource random,
                      GemSpawner spawner, EventBus bus) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
        this.random = Objects.requireNonNull(random, "random");
        this.spawner = Objects.requireNonNull(spawner, "spawner");
        this.bus = Objects.requireNonNull(bus, "bus");
    }

    /**
     * Advances the game by one turn, moving the hero in the given direction and resolving all
     * resulting effects.
     *
     * @param state the mutable game state; must not be {@code null}
     * @param direction the direction in which the hero attempts to move; must not be {@code null}
     * @throws NullPointerException if {@code state} or {@code direction} is {@code null}
     * @throws GameOverException if the game is not {@link GameStatus#IN_PROGRESS}
     * @throws IllegalMoveException if the target cell is out of bounds or a {@link Cell#WALL}
     */
    public void move(GameState state, Direction direction) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(direction, "direction");

        if (state.status() != GameStatus.IN_PROGRESS) {
            throw new GameOverException("Game has already ended with status: " + state.status());
        }

        Position from = state.hero().position();
        Position target = step(from, direction);
        if (!state.maze().contains(target) || state.maze().cellAt(target) == Cell.WALL) {
            throw new IllegalMoveException("Cannot move " + direction + " to " + target);
        }

        state.hero().moveTo(target);
        state.nextTurn();
        bus.publish(new HeroMoved(from, target, state.turn()));

        applyCellEffects(state);
        if (state.status() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (isCaught(state)) {
            loseLife(state);
            if (state.status() != GameStatus.IN_PROGRESS) {
                return;
            }
        }

        moveEnemies(state);
        if (isCaught(state)) {
            loseLife(state);
            if (state.status() != GameStatus.IN_PROGRESS) {
                return;
            }
        }

        spawner.spawn(state, random);
    }

    private void applyCellEffects(GameState state) {
        Position pos = state.hero().position();
        Cell cell = state.maze().cellAt(pos);

        switch (cell) {
            case EXIT -> {
                finish(state, GameStatus.WON);
                return;
            }
            case WELL -> {
                loseLife(state);
                return;
            }
            case LOOPHOLE -> {
                Position partner = state.maze().partnerOf(pos);
                if (partner != null) {
                    state.hero().moveTo(partner);
                    bus.publish(new TeleportedThroughLoophole(pos, partner));
                }
            }
            default -> {
                // ENTRANCE and FLOOR have no intrinsic tile effect.
            }
        }

        if (state.removeGemAt(state.hero().position())) {
            state.hero().collectGem();
            bus.publish(new GemCollected(state.hero().gemsCollected(), state.hero().lives()));
        }
    }

    private void moveEnemies(GameState state) {
        Set<Position> occupied = new HashSet<>();
        for (MovableEnemy enemy : state.enemies()) {
            occupied.add(enemy.position());
        }

        for (MovableEnemy enemy : state.enemies()) {
            occupied.remove(enemy.position());
            MovementContext context = new MovementContext(
                    state.maze(), state.hero().position(), Set.copyOf(occupied), random);
            Position next = strategy.nextMove(enemy, context);
            enemy.moveTo(next);
            occupied.add(next);
        }
    }

    private boolean isCaught(GameState state) {
        Position heroPos = state.hero().position();
        for (MovableEnemy enemy : state.enemies()) {
            if (enemy.position().equals(heroPos)) {
                return true;
            }
        }
        return false;
    }

    private void teleportEnemiesAway(GameState state) {
        Position entrance = state.maze().entrance();
        java.util.List<Position> candidates = new java.util.ArrayList<>();
        java.util.List<Position> fallback = new java.util.ArrayList<>();
        for (Position cell : state.maze().floorCells()) {
            if (state.maze().isEnemyWalkable(cell)
                    && !state.maze().exits().contains(cell)
                    && !cell.equals(entrance)) {
                int dist = Math.abs(cell.x() - entrance.x()) + Math.abs(cell.y() - entrance.y());
                if (dist >= 4) {
                    candidates.add(cell);
                } else {
                    fallback.add(cell);
                }
            }
        }
        java.util.List<Position> pool = candidates.size() >= state.enemies().size()
                ? candidates
                : new java.util.ArrayList<>();
        if (pool.isEmpty()) {
            pool.addAll(candidates);
            pool.addAll(fallback);
        }
        Set<Position> blocked = new HashSet<>();
        for (MovableEnemy enemy : state.enemies()) {
            java.util.List<Position> safe = new java.util.ArrayList<>();
            for (Position candidate : pool) {
                blocked.add(candidate);
                if (isExitReachableWithout(state, blocked)) {
                    safe.add(candidate);
                }
                blocked.remove(candidate);
            }
            Position dest;
            if (!safe.isEmpty()) {
                dest = safe.get(random.nextInt(safe.size()));
                pool.remove(dest);
            } else if (!pool.isEmpty()) {
                dest = pool.remove(random.nextInt(pool.size()));
            } else {
                continue;
            }
            enemy.moveTo(dest);
            blocked.add(dest);
        }
    }

    private static boolean isExitReachableWithout(GameState state, Set<Position> blocked) {
        Position start = state.maze().entrance();
        java.util.List<Position> exits = state.maze().exits();
        if (exits.isEmpty()) {
            return true;
        }
        Set<Position> visited = new HashSet<>();
        java.util.Deque<Position> queue = new java.util.ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            if (exits.contains(cur)) {
                return true;
            }
            for (Direction dir : Direction.values()) {
                Position next = step(cur, dir);
                if (state.maze().contains(next)
                        && !visited.contains(next)
                        && !blocked.contains(next)
                        && state.maze().cellAt(next) != Cell.WALL
                        && state.maze().cellAt(next) != Cell.WELL) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private void loseLife(GameState state) {
        state.hero().loseLife();
        int livesLeft = state.hero().lives();
        Position respawn = state.maze().entrance();
        state.hero().moveTo(respawn);
        if (livesLeft > 0) {
            teleportEnemiesAway(state);
        }
        bus.publish(new LifeLost(respawn, livesLeft));
        if (livesLeft == 0) {
            finish(state, GameStatus.LOST);
        }
    }

    private void finish(GameState state, GameStatus result) {
        state.finish(result);
        bus.publish(new GameEnded(result == GameStatus.WON, state.turn()));
    }

    private static Position step(Position from, Direction direction) {
        return switch (direction) {
            case UP -> new Position(from.x(), from.y() - 1);
            case DOWN -> new Position(from.x(), from.y() + 1);
            case LEFT -> new Position(from.x() - 1, from.y());
            case RIGHT -> new Position(from.x() + 1, from.y());
        };
    }
}
