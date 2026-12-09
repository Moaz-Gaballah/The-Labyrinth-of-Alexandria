package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.adapter.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.adapter.JsonMazeSource;
import com.alexu.cse223.labyrinth.domain.adapter.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GuardianFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.EventLog;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyPlacer;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Spring configuration wiring domain services, the {@link GameRegistry} singleton, shipped maze
 * catalogue registration, and CORS rules for the Angular client.
 */
@Configuration
public class LabyrinthConfig {

    private static final double GEM_SPAWN_PROBABILITY = 0.15;
    private static final int MAX_BOARD_GEMS = 3;
    private static final List<String> SHIPPED_MAZE_IDS = List.of(
            "easy-1", "easy-2", "easy-3", "easy-4", "easy-5",
            "easy-6", "easy-7", "easy-8", "easy-9", "easy-10",
            "medium-1", "medium-2", "medium-3", "medium-4", "medium-5",
            "medium-6", "medium-7", "medium-8", "medium-9", "medium-10",
            "hard-1", "hard-2", "hard-3", "hard-4", "hard-5",
            "hard-6", "hard-7", "hard-8", "hard-9", "hard-10"
    );

    /**
     * Exposes the shared {@link GameRegistry} singleton as a Spring bean (also satisfying
     * {@code GameRepository}).
     *
     * @return the {@link GameRegistry} singleton instance
     */
    @Bean
    public GameRegistry gameRegistry() {
        return GameRegistry.getInstance();
    }

    /**
     * Provides the JSON classpath {@link MazeSource} loader.
     *
     * @return a {@link JsonMazeSource} reading from {@code classpath:mazes/}
     */
    @Bean
    public MazeSource mazeSource() {
        return new JsonMazeSource();
    }

    /**
     * Provides the {@link EnemyFactory} creating guardian enemies.
     *
     * @return a {@link GuardianFactory} instance
     */
    @Bean
    public EnemyFactory enemyFactory() {
        return new GuardianFactory();
    }

    /**
     * Provides the {@link EnemyPlacer} used to pick valid initial enemy coordinates.
     *
     * @return an {@link EnemyPlacer} instance
     */
    @Bean
    public EnemyPlacer enemyPlacer() {
        return new EnemyPlacer();
    }

    /**
     * Provides the {@link GemSpawner} configured with the spec defaults ({@code p = 0.15, G = 3}).
     *
     * @return a {@link GemSpawner} instance
     */
    @Bean
    public GemSpawner gemSpawner() {
        return new GemSpawner(GEM_SPAWN_PROBABILITY, MAX_BOARD_GEMS);
    }

    /**
     * Provides the {@link EventBus} used to publish domain gameplay events.
     *
     * @return an {@link EventBus} instance
     */
    @Bean
    public EventBus eventBus() {
        return new EventBus();
    }

    /**
     * Provides an {@link EventLog} subscribed to the shared {@link EventBus} for capturing
     * per-turn domain events.
     *
     * @param eventBus the event bus to subscribe to
     * @return a subscribed {@link EventLog} instance
     */
    @Bean
    public EventLog eventLog(EventBus eventBus) {
        EventLog log = new EventLog();
        eventBus.subscribe(log);
        return log;
    }

    /**
     * Provides a default {@link GameEngine} bean wired to the first registered difficulty strategy.
     *
     * @param levelRegistry registry of available enemy movement strategies
     * @param gemSpawner gem spawner invoked on active turns
     * @param eventBus event bus receiving domain events
     * @return a {@link GameEngine} instance
     */
    @Bean
    public GameEngine gameEngine(
            LevelRegistry levelRegistry,
            GemSpawner gemSpawner,
            EventBus eventBus
    ) {
        String defaultLevelId = levelRegistry.ids().get(0);
        EnemyMovementStrategy defaultStrategy = levelRegistry.get(defaultLevelId);
        RandomSource random = new SeededRandomSource(System.nanoTime());
        return new GameEngine(defaultStrategy, random, gemSpawner, eventBus);
    }

    /**
     * Registers shipped maze metadata into {@link GameRegistry} on application startup.
     *
     * @param gameRegistry singleton registry holding the maze catalogue
     * @param mazeSource loader used to inspect shipped maze dimensions
     * @return {@link ApplicationRunner} populating the maze catalogue
     */
    @Bean
    public ApplicationRunner mazeCatalogueInitializer(GameRegistry gameRegistry, MazeSource mazeSource) {
        return args -> {
            for (String mazeId : SHIPPED_MAZE_IDS) {
                try {
                    Maze maze = mazeSource.load(mazeId);
                    Cell[][] cells = new Cell[maze.height()][maze.width()];
                    for (int y = 0; y < maze.height(); y++) {
                        for (int x = 0; x < maze.width(); x++) {
                            cells[y][x] = maze.cellAt(new Position(x, y));
                        }
                    }
                    gameRegistry.registerMaze(new MazeInfo(mazeId, mazeId, maze.width(), maze.height(), cells));
                } catch (InvalidMazeException ignored) {
                    // Shipped maze resource not present on classpath yet
                }
            }
        };
    }

    /**
     * Enables CORS for the Angular development server ({@code http://localhost:4200}) on {@code /api/**}.
     *
     * @return configured {@link WebMvcConfigurer}
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
            }
        };
    }
}
