package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.adapter.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.adapter.JsonMazeSource;
import com.alexu.cse223.labyrinth.domain.adapter.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GuardianFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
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
    private static final List<String> SHIPPED_MAZE_IDS = List.of("maze1", "maze2");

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
                    gameRegistry.registerMaze(new MazeInfo(mazeId, mazeId, maze.width(), maze.height()));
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
