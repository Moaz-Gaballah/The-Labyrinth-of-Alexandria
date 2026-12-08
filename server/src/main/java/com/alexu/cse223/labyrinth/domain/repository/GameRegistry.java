package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe Singleton holding live game sessions, their initial {@link SessionConfig} metadata,
 * and the shipped maze catalogue.
 *
 * <p>Uses double-checked locking with a private constructor so only one registry instance exists
 * across the JVM, backed by {@link ConcurrentHashMap} and {@link CopyOnWriteArrayList} for
 * thread-safe concurrent access.
 *
 * @see GameRepository
 * @see SessionConfig
 * @see MazeInfo
 */
public final class GameRegistry implements GameRepository {

    private static volatile GameRegistry instance;
    private final Map<String, GameState> sessions;
    private final Map<String, SessionConfig> configs;
    private final CopyOnWriteArrayList<MazeInfo> mazes;

    private GameRegistry() {
        this.sessions = new ConcurrentHashMap<>();
        this.configs = new ConcurrentHashMap<>();
        this.mazes = new CopyOnWriteArrayList<>();
    }

    /**
     * Returns the single shared {@link GameRegistry} instance using thread-safe double-checked
     * locking.
     *
     * @return the singleton {@link GameRegistry} instance, never {@code null}
     */
    public static GameRegistry getInstance() {
        if (instance == null) {
            synchronized (GameRegistry.class) {
                if (instance == null) {
                    instance = new GameRegistry();
                }
            }
        }
        return instance;
    }

    /**
     * Persists or updates a game session under the given identifier.
     *
     * @param gameId unique game session identifier; must not be {@code null}
     * @param state game state to store; must not be {@code null}
     * @return the stored {@link GameState}
     */
    @Override
    public GameState save(String gameId, GameState state) {
        sessions.put(gameId, state);
        return state;
    }

    /**
     * Finds a game session by its identifier.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return an {@link Optional} containing the matching {@link GameState}, or empty if absent
     */
    @Override
    public Optional<GameState> findById(String gameId) {
        return Optional.ofNullable(sessions.get(gameId));
    }

    /**
     * Checks whether a game session exists for the given identifier.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return {@code true} if a session is stored for {@code gameId}
     */
    @Override
    public boolean existsById(String gameId) {
        return sessions.containsKey(gameId);
    }

    /**
     * Removes both the game session state and its {@link SessionConfig} for {@code gameId},
     * doing nothing if absent.
     *
     * @param gameId game session identifier; must not be {@code null}
     */
    @Override
    public void deleteById(String gameId) {
        sessions.remove(gameId);
        configs.remove(gameId);
    }

    /**
     * Stores or replaces the {@link SessionConfig} metadata for a game session.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @param config session configuration metadata; must not be {@code null}
     */
    @Override
    public void saveConfig(String gameId, SessionConfig config) {
        configs.put(gameId, config);
    }

    /**
     * Retrieves the {@link SessionConfig} metadata for a game session.
     *
     * @param gameId game session identifier; must not be {@code null}
     * @return an {@link Optional} containing the {@link SessionConfig}, or empty if absent
     */
    @Override
    public Optional<SessionConfig> findConfig(String gameId) {
        return Optional.ofNullable(configs.get(gameId));
    }

    /**
     * Registers maze metadata into the catalogue if not already present.
     *
     * @param mazeInfo maze descriptor to register; must not be {@code null}
     */
    public void registerMaze(MazeInfo mazeInfo) {
        mazes.addIfAbsent(mazeInfo);
    }

    /**
     * Returns an unmodifiable snapshot of all registered mazes.
     *
     * @return unmodifiable list of {@link MazeInfo} entries, never {@code null}
     */
    public List<MazeInfo> listMazes() {
        return List.copyOf(mazes);
    }

    /**
     * Clears all stored sessions, session configurations, and registered mazes. Intended for
     * isolating unit tests against the shared singleton.
     */
    public void clear() {
        sessions.clear();
        configs.clear();
        mazes.clear();
    }
}
