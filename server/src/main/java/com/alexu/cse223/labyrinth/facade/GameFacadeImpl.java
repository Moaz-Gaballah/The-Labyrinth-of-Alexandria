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
import java.util.NoSuchElementException;

/**
 * Default {@link GameFacade} implementation coordinating {@link GameEngine},
 * {@link GameRepository}, {@link HudProjector}, {@link LevelRegistry}, and {@link GameRegistry}.
 */
@Service
public class GameFacadeImpl implements GameFacade {

    private final GameEngine gameEngine;
    private final GameRepository gameRepository;
    private final HudProjector hudProjector;
    private final LevelRegistry levelRegistry;
    private final GameRegistry gameRegistry;

    /**
     * Constructs the facade with its required domain collaborators.
     *
     * @param gameEngine domain turn engine
     * @param gameRepository session repository
     * @param hudProjector event-driven HUD projector
     * @param levelRegistry registry mapping level ids to enemy strategies
     * @param gameRegistry singleton registry for live sessions and maze catalogue
     */
    public GameFacadeImpl(
            GameEngine gameEngine,
            GameRepository gameRepository,
            HudProjector hudProjector,
            LevelRegistry levelRegistry,
            GameRegistry gameRegistry
    ) {
        this.gameEngine = gameEngine;
        this.gameRepository = gameRepository;
        this.hudProjector = hudProjector;
        this.levelRegistry = levelRegistry;
        this.gameRegistry = gameRegistry;
    }

    @Override
    public String startGame(String playerName, String mazeId, String levelId, Long seed) {
        // Validate levelId via levelRegistry.get(levelId) and assemble GameState via Member A's builder/factory.
        throw new UnsupportedOperationException("startGame pending Member A maze/builder implementation");
    }

    @Override
    public GameState move(String gameId, Direction direction) {
        GameState current = getGame(gameId);
        gameEngine.move(current, direction);
        return gameRepository.save(gameId, current);
    }

    @Override
    public GameState getGame(String gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found: " + gameId));
    }

    @Override
    public HudState getHud(String gameId) {
        getGame(gameId);
        return hudProjector.state();
    }

    @Override
    public GameState restart(String gameId) {
        getGame(gameId);
        // Re-initialize GameState using the session's original mazeId, levelId, and seed.
        throw new UnsupportedOperationException("restart pending Member A maze/builder implementation");
    }

    @Override
    public void deleteGame(String gameId) {
        if (!gameRepository.existsById(gameId)) {
            throw new NoSuchElementException("Game not found: " + gameId);
        }
        gameRepository.deleteById(gameId);
    }

    @Override
    public List<MazeInfo> listMazes() {
        return gameRegistry.listMazes();
    }
}
