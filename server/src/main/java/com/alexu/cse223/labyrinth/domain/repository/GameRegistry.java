package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe Singleton holding live game sessions and the shipped maze catalogue.
 */
public final class GameRegistry implements GameRepository {

    // members
    private static volatile GameRegistry instance;
    private final Map<String, GameState> sessions;
    private final CopyOnWriteArrayList<MazeInfo> mazes;

    private GameRegistry() {
        this.sessions = new ConcurrentHashMap<>();
        this.mazes = new CopyOnWriteArrayList<>();
    }

    /**
     * Returns the single shared {@link GameRegistry} instance (thread-safe).
     */
    public static GameRegistry getInstance() {
        if(instance == null){
            synchronized(GameRegistry.class){
                if(instance == null){
                    instance = new GameRegistry();
                }
            }
        }

        return instance;
    }

    @Override
    public GameState save(String gameId, GameState state) {
        sessions.put(gameId, state);
        return state;
    }

    @Override
    public Optional<GameState> findById(String gameId) {
        return Optional.ofNullable(sessions.get(gameId));
    }

    @Override
    public boolean existsById(String gameId) {
        return sessions.containsKey(gameId);
    }

    @Override
    public void deleteById(String gameId) {
        sessions.remove(gameId);
    }

    /**
     * Registers maze metadata into the catalogue.
     */
    public void registerMaze(MazeInfo mazeInfo) {
        mazes.addIfAbsent(mazeInfo);
    }

    /**
     * Returns an unmodifiable snapshot of registered mazes.
     */
    public List<MazeInfo> listMazes() {
        return List.copyOf(mazes);
    }

    /**
     * Clears all live sessions and registered mazes (for test isolation).
     */
    public void clear() {
        sessions.clear();
        mazes.clear();
    }
}
