package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameState;

import java.util.Optional;

/**
 * Repository contract for storing and retrieving live {@link GameState} sessions and their
 * {@link SessionConfig} metadata by session identifier.
 */
public interface GameRepository {

    /**
     * Persists or updates a game session under the given identifier.
     *
     * @param gameId unique game session identifier; must not be {@code null}
     * @param state game state to save; must not be {@code null}
     * @return saved {@link GameState}, never {@code null}
     */
    GameState save(String gameId, GameState state);

    /**
     * Finds a game session by its identifier.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return matching {@link GameState}, or empty if not found
     */
    Optional<GameState> findById(String gameId);

    /**
     * Checks whether a game session exists.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return {@code true} if present
     */
    boolean existsById(String gameId);

    /**
     * Deletes a game session and its associated configuration by identifier.
     *
     * @param gameId game session identifier; must not be {@code null}
     */
    void deleteById(String gameId);

    /**
     * Stores or replaces the initial {@link SessionConfig} for a game session.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @param config session configuration metadata; must not be {@code null}
     */
    void saveConfig(String gameId, SessionConfig config);

    /**
     * Retrieves the {@link SessionConfig} for a game session.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return matching {@link SessionConfig}, or empty if not found
     */
    Optional<SessionConfig> findConfig(String gameId);
}
