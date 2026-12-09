package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link GameRegistry}.
 *
 * GameState and MazeInfo are mocked on purpose: the registry only stores and returns them,
 * so these tests do not depend on what is inside them (or on Member A's code).
 *
 * GameRegistry is a Singleton, so state survives between tests. clear() in @BeforeEach
 * gives every test a clean registry.
 */
class GameRegistryTest {

    private GameRegistry registry;

    @BeforeEach
    void setUp() {
        registry = GameRegistry.getInstance();
        registry.clear();
    }

    // ---------- Singleton ----------

    @Test
    void getInstance_returnsSameInstance() {
        assertSame(GameRegistry.getInstance(), GameRegistry.getInstance());
    }

    @Test
    void getInstance_calledFromManyThreads_alwaysReturnsSameInstance() throws Exception {
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        Set<GameRegistry> seen = ConcurrentHashMap.newKeySet();

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();               // release all threads at the same moment
                    seen.add(GameRegistry.getInstance());
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> f : futures) {
                f.get(5, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, seen.size(), "every thread must see the same registry");
    }

    // ---------- Sessions ----------

    @Test
    void save_returnsTheSavedState() {
        GameState state = mock(GameState.class);

        assertSame(state, registry.save("g1", state));
    }

    @Test
    void save_thenFindById_returnsSameState() {
        GameState state = mock(GameState.class);

        registry.save("g1", state);

        Optional<GameState> found = registry.findById("g1");
        assertTrue(found.isPresent());
        assertSame(state, found.get());
    }

    @Test
    void save_sameIdTwice_replacesPreviousState() {
        GameState first = mock(GameState.class);
        GameState second = mock(GameState.class);

        registry.save("g1", first);
        registry.save("g1", second);

        assertSame(second, registry.findById("g1").orElseThrow());
    }

    @Test
    void save_differentIds_keepsGamesSeparate() {
        GameState a = mock(GameState.class);
        GameState b = mock(GameState.class);

        registry.save("a", a);
        registry.save("b", b);

        assertSame(a, registry.findById("a").orElseThrow());
        assertSame(b, registry.findById("b").orElseThrow());
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        assertTrue(registry.findById("missing").isEmpty());
    }

    @Test
    void existsById_reflectsSaveAndDelete() {
        assertFalse(registry.existsById("g1"));

        registry.save("g1", mock(GameState.class));
        assertTrue(registry.existsById("g1"));

        registry.deleteById("g1");
        assertFalse(registry.existsById("g1"));
    }

    @Test
    void deleteById_removesGame() {
        registry.save("g1", mock(GameState.class));

        registry.deleteById("g1");

        assertTrue(registry.findById("g1").isEmpty());
    }

    @Test
    void deleteById_unknownId_doesNotThrow() {
        registry.deleteById("missing");   // must be harmless
        assertFalse(registry.existsById("missing"));
    }

    @Test
    void deleteById_onlyRemovesThatGame() {
        registry.save("keep", mock(GameState.class));
        registry.save("drop", mock(GameState.class));

        registry.deleteById("drop");

        assertTrue(registry.existsById("keep"));
        assertFalse(registry.existsById("drop"));
    }

    // ---------- Session Configs ----------

    @Test
    void saveConfig_thenFindConfig_returnsSameConfig() {
        SessionConfig config = new SessionConfig("Moaz", "maze1", "EASY", 42L);

        registry.saveConfig("g1", config);

        Optional<SessionConfig> found = registry.findConfig("g1");
        assertTrue(found.isPresent());
        assertEquals(config, found.get());
    }

    @Test
    void findConfig_unknownId_returnsEmpty() {
        assertTrue(registry.findConfig("missing").isEmpty());
    }

    @Test
    void saveConfig_sameIdTwice_replacesPreviousConfig() {
        SessionConfig first = new SessionConfig("Moaz", "maze1", "EASY", 1L);
        SessionConfig second = new SessionConfig("Ali", "maze2", "HARD", 2L);

        registry.saveConfig("g1", first);
        registry.saveConfig("g1", second);

        assertEquals(second, registry.findConfig("g1").orElseThrow());
    }

    @Test
    void deleteById_removesSessionAndConfig() {
        registry.save("g1", mock(GameState.class));
        registry.saveConfig("g1", new SessionConfig("Moaz", "maze1", "EASY", 42L));

        registry.deleteById("g1");

        assertTrue(registry.findById("g1").isEmpty());
        assertTrue(registry.findConfig("g1").isEmpty());
    }

    // ---------- Maze catalogue ----------

    @Test
    void listMazes_initiallyEmpty() {
        assertTrue(registry.listMazes().isEmpty());
    }

    @Test
    void registerMaze_thenListMazes_containsIt() {
        MazeInfo maze = mock(MazeInfo.class);

        registry.registerMaze(maze);

        List<MazeInfo> mazes = registry.listMazes();
        assertEquals(1, mazes.size());
        assertSame(maze, mazes.get(0));
    }

    @Test
    void registerMaze_duplicate_isStoredOnce() {
        MazeInfo maze = mock(MazeInfo.class);

        registry.registerMaze(maze);
        registry.registerMaze(maze);

        assertEquals(1, registry.listMazes().size());
    }

    @Test
    void registerMaze_differentMazes_areAllStored() {
        registry.registerMaze(mock(MazeInfo.class));
        registry.registerMaze(mock(MazeInfo.class));

        assertEquals(2, registry.listMazes().size());
    }

    @Test
    void listMazes_returnsUnmodifiableList() {
        registry.registerMaze(mock(MazeInfo.class));

        List<MazeInfo> mazes = registry.listMazes();

        assertThrows(UnsupportedOperationException.class, () -> mazes.add(mock(MazeInfo.class)));
        assertThrows(UnsupportedOperationException.class, mazes::clear);
    }

    @Test
    void listMazes_isASnapshot_laterRegistrationsDoNotChangeIt() {
        registry.registerMaze(mock(MazeInfo.class));
        List<MazeInfo> snapshot = registry.listMazes();

        registry.registerMaze(mock(MazeInfo.class));

        assertEquals(1, snapshot.size());
        assertEquals(2, registry.listMazes().size());
        assertNotSame(snapshot, registry.listMazes());
    }

    // ---------- clear ----------

    @Test
    void clear_removesSessionsConfigsAndMazes() {
        registry.save("g1", mock(GameState.class));
        registry.saveConfig("g1", new SessionConfig("Moaz", "maze1", "EASY", 42L));
        registry.registerMaze(mock(MazeInfo.class));

        registry.clear();

        assertFalse(registry.existsById("g1"));
        assertTrue(registry.findConfig("g1").isEmpty());
        assertTrue(registry.listMazes().isEmpty());
    }

    // ---------- Concurrency on the internal state ----------

    @Test
    void save_fromManyThreads_losesNothing() throws Exception {
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                final String id = "game-" + i;
                futures.add(pool.submit(() -> {
                    startGate.await();
                    registry.save(id, mock(GameState.class));
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> f : futures) {
                f.get(5, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        for (int i = 0; i < threads; i++) {
            assertTrue(registry.existsById("game-" + i), "game-" + i + " was lost");
        }
    }

    @Test
    void registerMaze_sameMazeFromManyThreads_isStoredOnce() throws Exception {
        int threads = 50;
        MazeInfo maze = mock(MazeInfo.class);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    registry.registerMaze(maze);
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> f : futures) {
                f.get(5, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, registry.listMazes().size());
    }

    @Test
    void saveConfig_fromManyThreads_losesNothing() throws Exception {
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                final String id = "game-" + i;
                final SessionConfig config = new SessionConfig("Player-" + i, "maze1", "EASY", i);
                futures.add(pool.submit(() -> {
                    startGate.await();
                    registry.saveConfig(id, config);
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> f : futures) {
                f.get(5, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        for (int i = 0; i < threads; i++) {
            assertTrue(registry.findConfig("game-" + i).isPresent(), "config for game-" + i + " was lost");
        }
    }
}