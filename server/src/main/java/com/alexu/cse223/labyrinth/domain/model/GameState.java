package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Holds the mutable state of a single labyrinth game session.
 *
 * <p>The aggregate tracks the maze, hero, enemies, uncollected gems, turn count, start time, and
 * game status. Enemy and gem collections are exposed through read-only views; gems must be added
 * or removed through {@link #addGem(Gem)} and {@link #removeGemAt(Position)}.
 *
 * <p>This class is not thread-safe. Callers must provide external synchronization when a single
 * instance is accessed by multiple threads.
 *
 * @see Maze
 * @see Hero
 * @see GameStatus
 */
public class GameState {

    private final Maze maze;
    private final Hero hero;
    private final List<MovableEnemy> enemies;
    private final Set<Gem> gems;
    private final Instant startedAt;

    private int turn;
    private GameStatus status;

    /**
     * Creates a new game in {@link GameStatus#IN_PROGRESS} at turn {@code 0} with no gems.
     *
     * @param maze the validated maze for this session; must not be {@code null}
     * @param hero the hero participating in this session; must not be {@code null}
     * @param enemies the initial enemies; must not be {@code null} or contain {@code null}
     * @param startedAt the instant at which the session started; must not be {@code null}
     * @throws NullPointerException if any argument is {@code null} or if {@code enemies}
     *     contains a {@code null} element
     */
    public GameState(Maze maze, Hero hero, List<MovableEnemy> enemies, Instant startedAt) {
        this.maze = Objects.requireNonNull(maze, "maze");
        this.hero = Objects.requireNonNull(hero, "hero");
        this.enemies = List.copyOf(Objects.requireNonNull(enemies, "enemies"));
        this.gems = new HashSet<>();
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
        this.turn = 0;
        this.status = GameStatus.IN_PROGRESS;
    }

    /**
     * Returns the maze associated with this session.
     *
     * @return the maze, never {@code null}
     */
    public Maze maze() {
        return this.maze;
    }

    /**
     * Returns the hero participating in this session.
     *
     * @return the hero, never {@code null}
     */
    public Hero hero() {
        return this.hero;
    }

    /**
     * Returns an unmodifiable snapshot of the enemies supplied at construction.
     *
     * @return an unmodifiable list of enemies, never {@code null}
     */
    public List<MovableEnemy> enemies() {
        return this.enemies;
    }

    /**
     * Returns an unmodifiable view of the uncollected gems.
     *
     * <p>The view reflects later changes made through {@link #addGem(Gem)} and
     * {@link #removeGemAt(Position)}.
     *
     * @return an unmodifiable set of gems, never {@code null}
     */
    public Set<Gem> gems() {
        return Collections.unmodifiableSet(this.gems);
    }

    /**
     * Returns the current turn number.
     *
     * @return the number of turns completed, starting at {@code 0}
     */
    public int turn() {
        return this.turn;
    }

    /**
     * Returns the current game status.
     *
     * @return the status, never {@code null}
     */
    public GameStatus status() {
        return this.status;
    }

    /**
     * Calculates the time elapsed since the session started.
     *
     * @param now the current instant; must not be {@code null}
     * @return the non-negative elapsed time; {@link Duration#ZERO} if {@code now} precedes the
     *     start instant
     * @throws NullPointerException if {@code now} is {@code null}
     */
    public Duration elapsed(Instant now) {
        Objects.requireNonNull(now, "now");
        Duration elapsed = Duration.between(this.startedAt, now);
        return elapsed.isNegative() ? Duration.ZERO : elapsed;
    }

    /**
     * Advances the turn counter by one.
     */
    public void nextTurn() {
        this.turn++;
    }

    /**
     * Adds a gem to the board.
     *
     * <p>If an equal gem is already present, the set is unchanged.
     *
     * @param gem the gem to add; must not be {@code null}
     * @throws NullPointerException if {@code gem} is {@code null}
     */
    public void addGem(Gem gem) {
        this.gems.add(Objects.requireNonNull(gem, "gem"));
    }

    /**
     * Removes the gem at the given position, if one is present.
     *
     * @param position the position to check; must not be {@code null}
     * @return {@code true} if a gem was removed, otherwise {@code false}
     * @throws NullPointerException if {@code position} is {@code null}
     */
    public boolean removeGemAt(Position position) {
        Objects.requireNonNull(position, "position");
        return this.gems.remove(new Gem(position));
    }

    /**
     * Marks the game as finished with a terminal status.
     *
     * @param result the terminal status; must be {@link GameStatus#WON} or
     *     {@link GameStatus#LOST}
     * @throws IllegalArgumentException if {@code result} is {@link GameStatus#IN_PROGRESS}
     * @throws NullPointerException if {@code result} is {@code null}
     */
    public void finish(GameStatus result) {
        Objects.requireNonNull(result, "result");
        if (result == GameStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("result must be WON or LOST");
        }
        this.status = result;
    }
}
