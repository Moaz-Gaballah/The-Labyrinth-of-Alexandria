package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.repository.SessionConfig;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyPlacer;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Default {@link GameFacade} implementation coordinating the turn engine, session repository,
 * HUD projection, level registry, maze catalogue, and enemy placement.
 *
 * <p>Holds no mutable session state of its own; session states and configurations are delegated
 * to {@link GameRepository} and {@link GameRegistry}.
 *
 * @see GameFacade
 * @see GameRepository
 * @see GameRegistry
 */
@Service
public class GameFacadeImpl implements GameFacade {

    private static final int DEFAULT_ENEMY_COUNT = 3;

    private static int enemyCountForLevel(String levelId, long seed) {
        RandomSource rng = new SeededRandomSource(seed);
        return switch (levelId) {
            case "EASY" -> 1 + rng.nextInt(3);
            case "MEDIUM" -> 2 + rng.nextInt(3);
            case "HARD" -> 3 + rng.nextInt(4);
            default -> DEFAULT_ENEMY_COUNT;
        };
    }

    private final GameEngine gameEngine;
    private final GameRepository gameRepository;
    private final LevelRegistry levelRegistry;
    private final GameRegistry gameRegistry;
    private final MazeSource mazeSource;
    private final EnemyFactory enemyFactory;
    private final EnemyPlacer enemyPlacer;
    private final GemSpawner gemSpawner;
    private final EventBus eventBus;

    /**
     * Creates a facade wired with its required domain and repository collaborators.
     */
    public GameFacadeImpl(
            GameEngine gameEngine,
            GameRepository gameRepository,
            LevelRegistry levelRegistry,
            GameRegistry gameRegistry,
            MazeSource mazeSource,
            EnemyFactory enemyFactory,
            EnemyPlacer enemyPlacer
    ) {
        this(gameEngine, gameRepository, levelRegistry, gameRegistry,
                mazeSource, enemyFactory, enemyPlacer, null, null);
    }

    @Autowired
    public GameFacadeImpl(
            GameEngine gameEngine,
            GameRepository gameRepository,
            LevelRegistry levelRegistry,
            GameRegistry gameRegistry,
            MazeSource mazeSource,
            EnemyFactory enemyFactory,
            EnemyPlacer enemyPlacer,
            GemSpawner gemSpawner,
            EventBus eventBus
    ) {
        this.gameEngine = gameEngine;
        this.gameRepository = gameRepository;
        this.levelRegistry = levelRegistry;
        this.gameRegistry = gameRegistry;
        this.mazeSource = mazeSource;
        this.enemyFactory = enemyFactory;
        this.enemyPlacer = enemyPlacer;
        this.gemSpawner = gemSpawner;
        this.eventBus = eventBus;
    }

    /**
     * {@inheritDoc}
     *
     * @param playerName non-blank player display name
     * @param mazeId non-blank identifier of the maze to load
     * @param levelId non-blank difficulty level identifier registered in {@link LevelRegistry}
     * @param seed optional RNG seed for deterministic replay; may be {@code null}
     * @return generated unique game session identifier
     * @throws IllegalArgumentException if any required argument is blank or {@code levelId} is unknown
     */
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

        levelRegistry.get(levelId);

        long effectiveSeed = (seed != null) ? seed : ThreadLocalRandom.current().nextLong();
        String gameId = UUID.randomUUID().toString();

        int enemyCount = enemyCountForLevel(levelId, effectiveSeed);
        GameState initialState = buildInitialState(mazeId, enemyCount, effectiveSeed);
        gameRepository.saveConfig(gameId, new SessionConfig(playerName, mazeId, levelId, effectiveSeed));
        gameRepository.save(gameId, initialState);

        return gameId;
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank active game session identifier
     * @param direction hero movement direction; must not be {@code null}
     * @return updated {@link GameState}
     * @throws IllegalArgumentException if {@code gameId} is blank or {@code direction} is {@code null}
     * @throws NoSuchElementException if no session exists for {@code gameId}
     * @throws GameOverException if the game has already ended
     * @throws IllegalMoveException if the move targets a wall or lies out of bounds
     */
    @Override
    public GameState move(String gameId, Direction direction) {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("gameId must not be blank");
        }
        if (direction == null) {
            throw new IllegalArgumentException("direction must not be null");
        }

        GameState current = getGame(gameId);
        if (gemSpawner != null && eventBus != null) {
            SessionConfig config = requireConfig(gameId);
            EnemyMovementStrategy strategy = levelRegistry.get(config.levelId());
            RandomSource turnRandom = new SeededRandomSource(config.seed() + current.turn());
            new GameEngine(strategy, turnRandom, gemSpawner, eventBus).move(current, direction);
        } else {
            gameEngine.move(current, direction);
        }
        return gameRepository.save(gameId, current);
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank game session identifier
     * @return current {@link GameState}
     * @throws IllegalArgumentException if {@code gameId} is blank
     * @throws NoSuchElementException if no session exists for {@code gameId}
     */
    @Override
    public GameState getGame(String gameId) {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("gameId must not be blank");
        }
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found: " + gameId));
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank game session identifier
     * @return current {@link HudState} including compass bearing toward the nearest exit
     * @throws IllegalArgumentException if {@code gameId} is blank
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    @Override
    public HudState getHud(String gameId) {
        GameState state = getGame(gameId);
        SessionConfig config = requireConfig(gameId);
        HudProjector hud = new HudProjector(
                state.maze(),
                new HudState(
                        state.hero().lives(),
                        state.hero().position(),
                        state.turn(),
                        state.hero().gemsCollected(),
                        config.levelId(),
                        0.0
                )
        );
        return hud.state();
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank game session identifier
     * @return reset {@link GameState}
     * @throws IllegalArgumentException if {@code gameId} is blank or the stored level is unknown
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    @Override
    public GameState restart(String gameId) {
        getGame(gameId);
        SessionConfig config = requireConfig(gameId);

        levelRegistry.get(config.levelId());
        // TODO: use strategy.enemyCount() once Member B adds it to EnemyMovementStrategy
        GameState resetState = buildInitialState(config.mazeId(), DEFAULT_ENEMY_COUNT, config.seed());
        return gameRepository.save(gameId, resetState);
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank game session identifier
     * @throws IllegalArgumentException if {@code gameId} is blank
     * @throws NoSuchElementException if no session exists for {@code gameId}
     */
    @Override
    public void deleteGame(String gameId) {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("gameId must not be blank");
        }
        if (!gameRepository.existsById(gameId)) {
            throw new NoSuchElementException("Game not found: " + gameId);
        }
        gameRepository.deleteById(gameId);
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank game session identifier
     * @return stored {@link SessionConfig}
     * @throws IllegalArgumentException if {@code gameId} is blank
     * @throws NoSuchElementException if no session or configuration exists for {@code gameId}
     */
    @Override
    public SessionConfig getSessionConfig(String gameId) {
        getGame(gameId);
        return requireConfig(gameId);
    }

    /**
     * {@inheritDoc}
     *
     * @return unmodifiable list of {@link MazeInfo} entries
     */
    @Override
    public List<MazeInfo> listMazes() {
        return gameRegistry.listMazes();
    }

    private SessionConfig requireConfig(String gameId) {
        return gameRepository.findConfig(gameId)
                .orElseThrow(() -> new NoSuchElementException("Session config not found: " + gameId));
    }

    private GameState buildInitialState(String mazeId, int enemyCount, long effectiveSeed) {
        Maze maze = mazeSource.load(mazeId);
        Hero hero = new Hero(maze.entrance());

        RandomSource random = new SeededRandomSource(effectiveSeed);
        List<Position> enemyPositions = enemyPlacer.choosePositions(maze, enemyCount, random);
        List<MovableEnemy> enemies = enemyPositions.stream()
                .map(enemyFactory::create)
                .toList();

        return new GameState(maze, hero, enemies, Instant.now());
    }
}
