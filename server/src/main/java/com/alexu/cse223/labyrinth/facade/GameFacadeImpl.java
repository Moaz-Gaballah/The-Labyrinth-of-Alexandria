package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyPlacer;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * {@link GameFacade} implementation coordinating domain engine, repository,
 * HUD projector, level registry, and game registry.
 */
@Service
public class GameFacadeImpl implements GameFacade {

    private static final int DEFAULT_ENEMY_COUNT = 3;

    private final GameEngine gameEngine;
    private final GameRepository gameRepository;
    private final HudProjector hudProjector;
    private final LevelRegistry levelRegistry;
    private final GameRegistry gameRegistry;
    private final MazeSource mazeSource;
    private final EnemyFactory enemyFactory;
    private final EnemyPlacer enemyPlacer;


    public GameFacadeImpl(
            GameEngine gameEngine,
            GameRepository gameRepository,
            HudProjector hudProjector,
            LevelRegistry levelRegistry,
            GameRegistry gameRegistry,
            MazeSource mazeSource,
            EnemyFactory enemyFactory,
            EnemyPlacer enemyPlacer
    ) {
        this.gameEngine = gameEngine;
        this.gameRepository = gameRepository;
        this.hudProjector = hudProjector;
        this.levelRegistry = levelRegistry;
        this.gameRegistry = gameRegistry;
        this.mazeSource = mazeSource;
        this.enemyFactory = enemyFactory;
        this.enemyPlacer = enemyPlacer;
    }

    @Override
    public String startGame(String playerName, String mazeId, String levelId, Long seed) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("playerName must not be blank");
        }
        if (mazeId == null || mazeId.isBlank()) {
            throw new IllegalArgumentException("mazeId must not be blank");
        }
        if (levelId == null || levelId.isBlank()) {
            throw new IllegalArgumentException("levelId must not be blank");
        }

        // Validates that levelId is registered (throws if unknown)
        levelRegistry.get(levelId);

        long effectiveSeed = (seed != null) ? seed : ThreadLocalRandom.current().nextLong();
        String gameId = UUID.randomUUID().toString();

        GameState initialState = buildInitialState(mazeId, effectiveSeed);
        gameRepository.save(gameId, initialState);

        return gameId;
    }

    private GameState buildInitialState(String mazeId, long effectiveSeed) {
        Maze maze = mazeSource.load(mazeId);
        Hero hero = new Hero(maze.entrance());

        RandomSource random = new SeededRandomSource(effectiveSeed);
        List<Position> enemyPositions = enemyPlacer.choosePositions(maze, DEFAULT_ENEMY_COUNT, random);
        List<MovableEnemy> enemies = enemyPositions.stream()
                .map(enemyFactory::create)
                .toList();

        return new GameState(maze, hero, enemies, Instant.now());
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
