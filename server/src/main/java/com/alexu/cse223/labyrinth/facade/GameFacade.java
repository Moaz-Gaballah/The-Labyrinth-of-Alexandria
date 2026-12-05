package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;

import java.util.List;

/**
 * Single entry point into the Labyrinth domain layer (Facade pattern).
 * Hides the turn engine, maze catalogue, enemy strategies, and event projector
 * from the REST presentation layer.
 */
public interface GameFacade {

    /**
     * Starts a new game session.
     *
     * @param playerName player display name
     * @param mazeId identifier of the maze to load
     * @param levelId difficulty level identifier registered in {@code LevelRegistry}
     * @param seed optional RNG seed for deterministic replay
     * @return generated unique game session identifier
     * @throws IllegalArgumentException if arguments, mazeId, or levelId are invalid
     */
    String startGame(String playerName, String mazeId, String levelId, Long seed);

    /**
     * Executes one hero move and advances the turn.
     *
     * @param gameId active game session identifier
     * @param direction direction to move the hero
     * @return updated {@link GameState}
     * @throws java.util.NoSuchElementException if no game exists for {@code gameId}
     * @throws com.alexu.cse223.labyrinth.domain.engine.GameOverException if the game has ended
     * @throws com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException if blocked or out of bounds
     */
    GameState move(String gameId, Direction direction);

    /**
     * Retrieves the current state of an existing game session.
     *
     * @param gameId game session identifier
     * @return current {@link GameState}
     * @throws java.util.NoSuchElementException if no game exists for {@code gameId}
     */
    GameState getGame(String gameId);

    /**
     * Retrieves the event-projected HUD snapshot for a game session.
     *
     * @param gameId game session identifier
     * @return current {@link HudState}
     * @throws java.util.NoSuchElementException if no game exists for {@code gameId}
     */
    HudState getHud(String gameId);

    /**
     * Restarts an existing game session using its original maze, level, and seed.
     *
     * @param gameId game session identifier
     * @return reset {@link GameState}
     * @throws java.util.NoSuchElementException if no game exists for {@code gameId}
     */
    GameState restart(String gameId);

    /**
     * Deletes an existing game session.
     *
     * @param gameId game session identifier
     * @throws java.util.NoSuchElementException if no game exists for {@code gameId}
     */
    void deleteGame(String gameId);

    /**
     * Lists all available shipped mazes.
     *
     * @return unmodifiable list of {@link MazeInfo} entries
     */
    List<MazeInfo> listMazes();
}
