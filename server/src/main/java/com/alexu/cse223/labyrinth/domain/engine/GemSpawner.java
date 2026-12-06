package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Periodically spawns collectible {@link Gem}s on unoccupied floor cells up to a configured cap.
 */
public class GemSpawner {

    private final double probability;
    private final int maxGems;

    /**
     * Creates a gem spawner with the given per-turn spawn probability and board cap.
     *
     * @param probability the probability in {@code [0.0, 1.0]} of spawning a gem when invoked
     * @param maxGems the maximum number of uncollected gems allowed on the board; must be
     *     non-negative
     * @throws IllegalArgumentException if {@code probability} is outside {@code [0.0, 1.0]} or
     *     {@code maxGems} is negative
     */
    public GemSpawner(double probability, int maxGems) {
        if (Double.isNaN(probability) || probability < 0.0 || probability > 1.0) {
            throw new IllegalArgumentException("probability must be in [0.0, 1.0]: " + probability);
        }
        if (maxGems < 0) {
            throw new IllegalArgumentException("maxGems must not be negative: " + maxGems);
        }
        this.probability = probability;
        this.maxGems = maxGems;
    }

    /**
     * Attempts to spawn one gem on a randomly chosen unoccupied floor cell.
     *
     * <p>No gem is spawned if the board already holds at least {@code maxGems} gems, if the
     * probability roll fails, or if no unoccupied floor cell is available.
     *
     * @param state the current game state; must not be {@code null}
     * @param random the randomness source; must not be {@code null}
     * @throws NullPointerException if {@code state} or {@code random} is {@code null}
     */
    public void spawn(GameState state, RandomSource random) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(random, "random");

        if (state.gems().size() >= maxGems) {
            return;
        }
        if (random.nextDouble() >= probability) {
            return;
        }

        Set<Position> occupied = new HashSet<>();
        occupied.add(state.hero().position());
        for (MovableEnemy enemy : state.enemies()) {
            occupied.add(enemy.position());
        }
        for (Gem gem : state.gems()) {
            occupied.add(gem.position());
        }

        List<Position> candidates = new ArrayList<>();
        for (Position floor : state.maze().floorCells()) {
            if (!occupied.contains(floor)) {
                candidates.add(floor);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }

        Position chosen = candidates.get(random.nextInt(candidates.size()));
        state.addGem(new Gem(chosen));
    }
}
