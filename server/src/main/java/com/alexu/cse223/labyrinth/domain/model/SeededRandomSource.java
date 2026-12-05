package com.alexu.cse223.labyrinth.domain.model;

import java.util.Random;

/**
 * Provides a deterministic {@link RandomSource} backed by a seeded {@link java.util.Random}.
 *
 * <p>Two instances created with the same seed produce the same sequence of values. The underlying
 * {@link java.util.Random} is thread-safe, but concurrent callers cannot rely on a deterministic
 * interleaving of calls.
 *
 * @see RandomSource
 */
public class SeededRandomSource implements RandomSource {

    private final Random random;

    /**
     * Creates a random source with the given seed.
     *
     * @param seed the seed for the underlying generator
     */
    public SeededRandomSource(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Returns a pseudorandom integer in the range {@code [0, bound)}.
     *
     * @param bound the exclusive upper bound; must be positive
     * @return a value greater than or equal to {@code 0} and less than {@code bound}
     * @throws IllegalArgumentException if {@code bound} is not positive
     */
    @Override
    public int nextInt(int bound) {
        return this.random.nextInt(bound);
    }

    /**
     * Returns a pseudorandom double in the range {@code [0.0, 1.0)}.
     *
     * @return a value greater than or equal to {@code 0.0} and less than {@code 1.0}
     */
    @Override
    public double nextDouble() {
        return this.random.nextDouble();
    }
}
