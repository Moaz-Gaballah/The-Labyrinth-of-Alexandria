package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.repository.SessionConfig;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Single entry point into the Labyrinth domain layer (Facade pattern).
 *
 * <p>Hides the turn engine, maze catalogue, enemy placement, enemy strategies, and HUD projection
 * from the REST presentation layer.
 */
public interface GameFacade {

    /**
     * Starts a new game session with the specified player, maze, difficulty level, and optional
     * RNG seed.
     *
     * <p>When {@code seed} is {@code null}, a random seed is generated and recorded so that
     * {@link #restart(String)} can replay the same initial enemy placement deterministically.
     *
     * @param playerName non-blank player display name
     * @param mazeId non-blank identifier of the maze to load
     * @param levelId non-blank difficulty level identifier registered in {@code LevelRegistry}
     * @param seed optional RNG seed for deterministic replay; may be {@code null}
     * @return generated unique game session identifier, never {@code null}
     * @throws IllegalArgumentException if any required string is {@code null}/blank, if
     *     {@code levelId} is unknown, or if enemy placement fails
     */
    String startGame(String playerName, String mazeId, String levelId, Long seed);

    /**
     * Executes one hero move in the given direction and persists the updated session state.
     *
     * @param gameId non-blank active game session identifier
     * @param direction movement direction; must not be {@code null}
     * @return updated {@link GameState}, never {@code null}
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank or
     *     {@code direction} is {@code null}
     * @throws NoSuchElementException if no session exists for {@code gameId}
     * @throws GameOverException if the game has already ended
     * @throws IllegalMoveException if the target cell is blocked by a wall or out of bounds
     */
    GameState move(String gameId, Direction direction);

    /**
     * Retrieves the current state of an existing game session.
     *
     * @param gameId non-blank game session identifier
     * @return current {@link GameState}, never {@code null}
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank
     * @throws NoSuchElementException if no session exists for {@code gameId}
     */
    GameState getGame(String gameId);

    /**
     * Projects the current HUD snapshot (lives, position, turn, gems, level, and compass bearing)
     * for an existing game session.
     *
     * @param gameId non-blank game session identifier
     * @return current {@link HudState}, never {@code null}
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    HudState getHud(String gameId);

    /**
     * Restarts an existing game session using its original maze, level, and seed.
     *
     * @param gameId non-blank game session identifier
     * @return freshly initialized {@link GameState}, never {@code null}
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank or the stored level
     *     is invalid
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    GameState restart(String gameId);

    /**
     * Deletes an existing game session and its associated configuration.
     *
     * @param gameId non-blank game session identifier
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank
     * @throws NoSuchElementException if no session exists for {@code gameId}
     */
    void deleteGame(String gameId);

    /**
     * Retrieves the initial {@link SessionConfig} metadata (player name, maze id, level id, seed)
     * for an existing game session.
     *
     * @param gameId non-blank game session identifier
     * @return stored {@link SessionConfig}, never {@code null}
     * @throws IllegalArgumentException if {@code gameId} is {@code null}/blank
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    SessionConfig getSessionConfig(String gameId);

    /**
     * Lists metadata for all available shipped mazes registered in the catalogue.
     *
     * @return unmodifiable list of {@link MazeInfo} entries, never {@code null}
     */
    List<MazeInfo> listMazes();
}
