package com.alexu.cse223.labyrinth.domain.model;

/**
 * Defines the random number operations required by game logic.
 *
 * <p>Implementations may be seeded so tests and replays are deterministic.
 *
 * @see SeededRandomSource
 */
public interface RandomSource {
    /**
     * Returns a pseudorandom integer in the range {@code [0, bound)}.
     *
     * @param bound the exclusive upper bound; must be positive
     * @return a value greater than or equal to {@code 0} and less than {@code bound}
     * @throws IllegalArgumentException if {@code bound} is not positive
     */
    int nextInt(int bound);

    /**
     * Returns a pseudorandom double in the range {@code [0.0, 1.0)}.
     *
     * @return a value greater than or equal to {@code 0.0} and less than {@code 1.0}
     */
    double nextDouble();
}
