package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * {@link GameFacade} implementation coordinating domain engine, repository,
 * HUD projector, level registry, and game registry.
 */
@Service
public class GameFacadeImpl implements GameFacade {

    public GameFacadeImpl(
            GameEngine gameEngine,
            GameRepository gameRepository,
            HudProjector hudProjector,
            LevelRegistry levelRegistry,
            GameRegistry gameRegistry
    ) {
        // TODO: store injected collaborators
    }

    @Override
    public String startGame(String playerName, String mazeId, String levelId, Long seed) {
        // TODO: validate inputs/levelId, build Maze & GameState, save to repository, return gameId
        throw new UnsupportedOperationException();
    }

    @Override
    public GameState move(String gameId, Direction direction) {
        // TODO: load game (404 if missing), call gameEngine.move(state, direction), save and return state
        throw new UnsupportedOperationException();
    }

    @Override
    public GameState getGame(String gameId) {
        // TODO: fetch game from repository or throw NoSuchElementException if missing
        throw new UnsupportedOperationException();
    }

    @Override
    public HudState getHud(String gameId) {
        // TODO: verify game exists, then return projected HudState from hudProjector
        throw new UnsupportedOperationException();
    }

    @Override
    public GameState restart(String gameId) {
        // TODO: verify game exists, reset GameState with original maze/level/seed, save and return
        throw new UnsupportedOperationException();
    }

    @Override
    public void deleteGame(String gameId) {
        // TODO: verify game exists (throw if missing), then delete from repository
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MazeInfo> listMazes() {
        // TODO: return available mazes from gameRegistry
        throw new UnsupportedOperationException();
    }
}
