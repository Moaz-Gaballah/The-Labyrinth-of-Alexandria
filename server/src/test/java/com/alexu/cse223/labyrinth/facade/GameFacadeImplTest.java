package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.MazeSource;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.repository.SessionConfig;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyPlacer;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link GameFacadeImpl} using Mockito mocks for domain and repository
 * collaborators.
 */
@ExtendWith(MockitoExtension.class)
class GameFacadeImplTest {

    @Mock
    private GameEngine gameEngine;
    @Mock
    private GameRepository gameRepository;
    @Mock
    private LevelRegistry levelRegistry;
    @Mock
    private GameRegistry gameRegistry;
    @Mock
    private MazeSource mazeSource;
    @Mock
    private EnemyFactory enemyFactory;
    @Mock
    private EnemyPlacer enemyPlacer;

    private GameFacadeImpl facade;

    @BeforeEach
    void setUp() {
        facade = new GameFacadeImpl(
                gameEngine,
                gameRepository,
                levelRegistry,
                gameRegistry,
                mazeSource,
                enemyFactory,
                enemyPlacer
        );
    }

    private static Maze sampleMaze() {
        Cell W = Cell.WALL;
        Cell F = Cell.FLOOR;
        Cell E = Cell.ENTRANCE;
        Cell X = Cell.EXIT;
        Cell[][] grid = {
                {W, W, W, W, W},
                {W, E, F, X, W},
                {W, F, F, F, W},
                {W, W, W, W, W}
        };
        return new Maze(grid, Map.of());
    }

    // ---------- startGame ----------

    @Test
    void startGame_withExplicitSeed_buildsAndSavesSessionAndConfig() {
        Maze maze = sampleMaze();
        List<Position> spawnPositions = List.of(
                new Position(1, 2), new Position(2, 2), new Position(3, 2)
        );
        MovableEnemy enemy1 = mock(MovableEnemy.class);
        MovableEnemy enemy2 = mock(MovableEnemy.class);
        MovableEnemy enemy3 = mock(MovableEnemy.class);

        when(levelRegistry.get("EASY")).thenReturn(mock(EnemyMovementStrategy.class));
        when(mazeSource.load("maze1")).thenReturn(maze);
        when(enemyPlacer.choosePositions(eq(maze), anyInt(), any(RandomSource.class)))
                .thenReturn(spawnPositions);
        when(enemyFactory.create(spawnPositions.get(0))).thenReturn(enemy1);
        when(enemyFactory.create(spawnPositions.get(1))).thenReturn(enemy2);
        when(enemyFactory.create(spawnPositions.get(2))).thenReturn(enemy3);
        when(gameRepository.save(any(), any(GameState.class)))
                .thenAnswer(inv -> inv.getArgument(1));

        String gameId = facade.startGame("Moaz", "maze1", "EASY", 42L);

        assertDoesNotThrow(() -> UUID.fromString(gameId));

        ArgumentCaptor<SessionConfig> configCaptor = ArgumentCaptor.forClass(SessionConfig.class);
        verify(gameRepository).saveConfig(eq(gameId), configCaptor.capture());
        assertEquals(new SessionConfig("Moaz", "maze1", "EASY", 42L), configCaptor.getValue());

        ArgumentCaptor<GameState> stateCaptor = ArgumentCaptor.forClass(GameState.class);
        verify(gameRepository).save(eq(gameId), stateCaptor.capture());
        GameState saved = stateCaptor.getValue();
        assertSame(maze, saved.maze());
        assertEquals(new Position(1, 1), saved.hero().position());
        assertEquals(3, saved.enemies().size());
    }

    @Test
    void startGame_withNullSeed_generatesSeedAndSavesSession() {
        Maze maze = sampleMaze();
        when(levelRegistry.get("MEDIUM")).thenReturn(mock(EnemyMovementStrategy.class));
        when(mazeSource.load("maze1")).thenReturn(maze);
        when(enemyPlacer.choosePositions(eq(maze), anyInt(), any(RandomSource.class)))
                .thenReturn(List.of());
        when(gameRepository.save(any(), any(GameState.class)))
                .thenAnswer(inv -> inv.getArgument(1));

        String gameId = facade.startGame("Moaz", "maze1", "MEDIUM", null);

        assertNotNull(gameId);
        verify(gameRepository).saveConfig(eq(gameId), any(SessionConfig.class));
        verify(gameRepository).save(eq(gameId), any(GameState.class));
    }

    @Test
    void startGame_blankArguments_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("  ", "maze1", "EASY", 1L));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame(null, "maze1", "EASY", 1L));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("Moaz", "", "EASY", 1L));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("Moaz", null, "EASY", 1L));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("Moaz", "maze1", "  ", 1L));
        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("Moaz", "maze1", null, 1L));

        verify(gameRepository, never()).save(any(), any());
        verify(gameRepository, never()).saveConfig(any(), any());
    }

    @Test
    void startGame_unknownLevel_propagatesIllegalArgumentExceptionWithoutSaving() {
        when(levelRegistry.get("NIGHTMARE"))
                .thenThrow(new IllegalArgumentException("Unknown level: NIGHTMARE"));

        assertThrows(IllegalArgumentException.class,
                () -> facade.startGame("Moaz", "maze1", "NIGHTMARE", 1L));

        verify(mazeSource, never()).load(any());
        verify(gameRepository, never()).save(any(), any());
    }

    // ---------- move ----------

    @Test
    void move_validGameAndDirection_delegatesToEngineAndSaves() {
        GameState current = mock(GameState.class);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(current));
        when(gameRepository.save("g1", current)).thenReturn(current);

        GameState result = facade.move("g1", Direction.RIGHT);

        assertSame(current, result);
        verify(gameEngine).move(current, Direction.RIGHT);
        verify(gameRepository).save("g1", current);
    }

    @Test
    void move_invalidArguments_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facade.move("", Direction.UP));
        assertThrows(IllegalArgumentException.class, () -> facade.move(null, Direction.UP));
        assertThrows(IllegalArgumentException.class, () -> facade.move("g1", null));
    }

    @Test
    void move_unknownGame_throwsNoSuchElementException() {
        when(gameRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> facade.move("missing", Direction.DOWN));
        verify(gameEngine, never()).move(any(), any());
    }

    @Test
    void move_engineThrowsGameOver_propagatesWithoutSaving() {
        GameState current = mock(GameState.class);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(current));
        doThrow(new GameOverException("Game ended")).when(gameEngine).move(current, Direction.UP);

        assertThrows(GameOverException.class, () -> facade.move("g1", Direction.UP));
        verify(gameRepository, never()).save(any(), any());
    }

    @Test
    void move_engineThrowsIllegalMove_propagatesWithoutSaving() {
        GameState current = mock(GameState.class);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(current));
        doThrow(new IllegalMoveException("Wall")).when(gameEngine).move(current, Direction.LEFT);

        assertThrows(IllegalMoveException.class, () -> facade.move("g1", Direction.LEFT));
        verify(gameRepository, never()).save(any(), any());
    }

    // ---------- getGame ----------

    @Test
    void getGame_existingId_returnsState() {
        GameState state = mock(GameState.class);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(state));

        assertSame(state, facade.getGame("g1"));
    }

    @Test
    void getGame_blankId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facade.getGame(" "));
        assertThrows(IllegalArgumentException.class, () -> facade.getGame(null));
    }

    @Test
    void getGame_unknownId_throwsNoSuchElementException() {
        when(gameRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> facade.getGame("missing"));
    }

    // ---------- getHud ----------

    @Test
    void getHud_existingSession_projectsHudStateAndBearing() {
        Maze maze = sampleMaze();
        Hero hero = new Hero(new Position(1, 1));
        hero.collectGem();
        GameState state = new GameState(maze, hero, List.of(), Instant.now());
        state.nextTurn();
        state.nextTurn();

        when(gameRepository.findById("g1")).thenReturn(Optional.of(state));
        when(gameRepository.findConfig("g1"))
                .thenReturn(Optional.of(new SessionConfig("Moaz", "maze1", "HARD", 99L)));

        HudState hud = facade.getHud("g1");

        assertEquals(4, hud.lives());
        assertEquals(new Position(1, 1), hud.position());
        assertEquals(2, hud.turn());
        assertEquals(1, hud.gems());
        assertEquals("HARD", hud.levelId());
        assertEquals(90.0, hud.bearing(), 1e-6);
    }

    @Test
    void getHud_missingGameOrConfig_throwsNoSuchElementException() {
        when(gameRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.getHud("missing"));

        when(gameRepository.findById("g1")).thenReturn(Optional.of(mock(GameState.class)));
        when(gameRepository.findConfig("g1")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.getHud("g1"));
    }

    // ---------- restart ----------

    @Test
    void restart_existingSession_rebuildsStateUsingStoredConfig() {
        Maze maze = sampleMaze();
        GameState existing = mock(GameState.class);
        SessionConfig config = new SessionConfig("Moaz", "maze2", "HARD", 77L);
        Position enemyPos = new Position(2, 2);
        MovableEnemy enemy = mock(MovableEnemy.class);

        when(gameRepository.findById("g1")).thenReturn(Optional.of(existing));
        when(gameRepository.findConfig("g1")).thenReturn(Optional.of(config));
        when(levelRegistry.get("HARD")).thenReturn(mock(EnemyMovementStrategy.class));
        when(mazeSource.load("maze2")).thenReturn(maze);
        when(enemyPlacer.choosePositions(eq(maze), anyInt(), any(RandomSource.class)))
                .thenReturn(List.of(enemyPos));
        when(enemyFactory.create(enemyPos)).thenReturn(enemy);
        when(gameRepository.save(eq("g1"), any(GameState.class)))
                .thenAnswer(inv -> inv.getArgument(1));

        GameState reset = facade.restart("g1");

        assertSame(maze, reset.maze());
        assertEquals(0, reset.turn());
        assertEquals(new Position(1, 1), reset.hero().position());
        assertEquals(List.of(enemy), reset.enemies());
        verify(gameRepository).save("g1", reset);
    }

    @Test
    void restart_blankOrMissingGame_throwsExpectedException() {
        assertThrows(IllegalArgumentException.class, () -> facade.restart("  "));

        when(gameRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.restart("missing"));

        when(gameRepository.findById("g1")).thenReturn(Optional.of(mock(GameState.class)));
        when(gameRepository.findConfig("g1")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.restart("g1"));
    }

    // ---------- deleteGame ----------

    @Test
    void deleteGame_existingSession_deletesFromRepository() {
        when(gameRepository.existsById("g1")).thenReturn(true);

        facade.deleteGame("g1");

        verify(gameRepository).deleteById("g1");
    }

    @Test
    void deleteGame_blankId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facade.deleteGame(""));
        assertThrows(IllegalArgumentException.class, () -> facade.deleteGame(null));
    }

    @Test
    void deleteGame_missingSession_throwsNoSuchElementExceptionWithoutDeleting() {
        when(gameRepository.existsById("missing")).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> facade.deleteGame("missing"));
        verify(gameRepository, never()).deleteById(any());
    }

    // ---------- getSessionConfig ----------

    @Test
    void getSessionConfig_existingSession_returnsConfig() {
        SessionConfig expected = new SessionConfig("Moaz", "maze1", "MEDIUM", 55L);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(mock(GameState.class)));
        when(gameRepository.findConfig("g1")).thenReturn(Optional.of(expected));

        assertEquals(expected, facade.getSessionConfig("g1"));
    }

    @Test
    void getSessionConfig_blankOrMissing_throwsExpectedException() {
        assertThrows(IllegalArgumentException.class, () -> facade.getSessionConfig(" "));

        when(gameRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.getSessionConfig("missing"));

        when(gameRepository.findById("g1")).thenReturn(Optional.of(mock(GameState.class)));
        when(gameRepository.findConfig("g1")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> facade.getSessionConfig("g1"));
    }

    // ---------- listMazes ----------

    @Test
    void listMazes_delegatesToRegistry() {
        List<MazeInfo> mazes = List.of(
                new MazeInfo("maze1", "Catacombs", 15, 11),
                new MazeInfo("maze2", "Burial Chamber", 19, 13)
        );
        when(gameRegistry.listMazes()).thenReturn(mazes);

        assertEquals(mazes, facade.listMazes());
        verify(gameRegistry).listMazes();
    }
}
