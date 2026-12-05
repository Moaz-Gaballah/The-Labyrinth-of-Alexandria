package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameState;

import java.util.Optional;

/**
 * Repository contract for storing and retrieving live {@link GameState} sessions by id.
 */
public interface GameRepository {

    /**
     * Persists or updates a game session under the given identifier.
     *
     * @param gameId unique game session identifier
     * @param state game state to save
     * @return saved {@link GameState}
     */
    GameState save(String gameId, GameState state);

    /**
     * Finds a game session by its identifier.
     *
     * @param gameId game session identifier
     * @return matching {@link GameState}, or empty if not found
     */
    Optional<GameState> findById(String gameId);

    /**
     * Checks whether a game session exists.
     *
     * @param gameId game session identifier
     * @return {@code true} if present
     */
    boolean existsById(String gameId);

    /**
     * Deletes a game session by its identifier.
     *
     * @param gameId game session identifier
     */
    void deleteById(String gameId);
}
