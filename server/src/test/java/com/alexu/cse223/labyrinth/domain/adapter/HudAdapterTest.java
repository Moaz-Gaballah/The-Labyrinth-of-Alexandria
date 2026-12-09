package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link HudAdapterImpl}.
 *
 * The adapter is a pure converter, so these tests build real domain objects where the
 * constructor is known (HudState, GameState, Hero, Position, Gem) and mock only the parts
 * that are awkward to build (Maze, enemies).
 */
class HudAdapterTest {

    private HudAdapterImpl adapter;

    @BeforeEach
    void setUp() {
        adapter = new HudAdapterImpl();
    }

    // ---------- helpers ----------

    /** Any cell that is not a loophole, so a test does not depend on the other constant names. */
    private static Cell plainCell() {
        return Arrays.stream(Cell.values())
                .filter(c -> c != Cell.LOOPHOLE)
                .findFirst()
                .orElseThrow();
    }

    /** A mocked maze of the given size where every cell is a plain (non-loophole) cell. */
    private static Maze mazeMock(int width, int height) {
        Maze maze = mock(Maze.class);
        when(maze.width()).thenReturn(width);
        when(maze.height()).thenReturn(height);
        when(maze.cellAt(any(Position.class))).thenReturn(plainCell());
        return maze;
    }

    private static MovableEnemy enemyAt(Position position) {
        MovableEnemy enemy = mock(MovableEnemy.class);
        when(enemy.position()).thenReturn(position);
        return enemy;
    }

    private static GameState stateWith(Maze maze, List<MovableEnemy> enemies) {
        return new GameState(maze, new Hero(new Position(1, 1)), enemies, Instant.now());
    }

    private static GameState simpleState() {
        return stateWith(mazeMock(3, 2), List.of());
    }

    // ---------- toHudDto ----------

    @Test
    void toHudDto_mapsAllFieldsAndMaxLives() {
        Position heroPosition = new Position(2, 3);
        HudState hud = new HudState(2, heroPosition, 5, 3, "EASY", 90.0);
        GameState state = simpleState();

        HudDto dto = adapter.toHudDto(hud, state);

        HudDto expected = new HudDto(
                "IN_PROGRESS", 2, Hero.MAX_LIVES, heroPosition, 5,
                hud.bearing(), hud.gems(), "EASY");
        assertEquals(expected, dto);
    }

    @Test
    void toHudDto_statusComesFromTheGameState() {
        HudState hud = new HudState(2, new Position(0, 0), 5, 3, "EASY", 0.0);
        GameState state = simpleState();
        state.finish(GameStatus.WON);

        HudDto dto = adapter.toHudDto(hud, state);

        HudDto expected = new HudDto(
                "WON", 2, Hero.MAX_LIVES, new Position(0, 0), 5,
                hud.bearing(), hud.gems(), "EASY");
        assertEquals(expected, dto);
    }

    @Test
    void toHudDto_nullInputs_throwsNullPointerException() {
        HudState hud = new HudState(2, new Position(0, 0), 5, 3, "EASY", 0.0);

        assertThrows(NullPointerException.class, () -> adapter.toHudDto(null, simpleState()));
        assertThrows(NullPointerException.class, () -> adapter.toHudDto(hud, null));
    }

    // ---------- toGameStateDto: simple fields ----------

    @Test
    void toGameStateDto_mapsScalarFields() {
        GameState state = simpleState();
        state.nextTurn();
        state.nextTurn();

        GameStateDto dto = adapter.toGameStateDto("g-1", "EASY", state);

        assertEquals("g-1", dto.gameId());
        assertEquals("IN_PROGRESS", dto.status());
        assertEquals("EASY", dto.level());
        assertEquals(2, dto.turn());
        assertEquals(state.hero().lives(), dto.lives());
        assertEquals(state.hero().gemsCollected(), dto.gemsCollected());
        assertEquals(state.hero().position(), dto.hero());
        assertEquals(Hero.MAX_LIVES, dto.maxLives());
    }

    @Test
    void toGameStateDto_finishedGame_statusIsTheEnumName() {
        GameState state = simpleState();
        state.finish(GameStatus.LOST);

        assertEquals("LOST", adapter.toGameStateDto("g-1", "EASY", state).status());
    }

    // ---------- toGameStateDto: enemies and gems ----------

    @Test
    void toGameStateDto_mapsEnemyPositionsInOrder() {
        Position first = new Position(0, 0);
        Position second = new Position(2, 1);
        GameState state = stateWith(mazeMock(3, 2), List.of(enemyAt(first), enemyAt(second)));

        GameStateDto dto = adapter.toGameStateDto("g-1", "EASY", state);

        assertEquals(List.of(first, second), dto.enemies());
    }

    @Test
    void toGameStateDto_noEnemies_givesEmptyList() {
        assertTrue(adapter.toGameStateDto("g-1", "EASY", simpleState()).enemies().isEmpty());
    }

    @Test
    void toGameStateDto_mapsGemPositions() {
        GameState state = simpleState();
        Position a = new Position(0, 1);
        Position b = new Position(2, 0);
        state.addGem(new Gem(a));
        state.addGem(new Gem(b));

        GameStateDto dto = adapter.toGameStateDto("g-1", "EASY", state);

        // Gems are stored in a set, so the order is not guaranteed: compare as sets.
        assertEquals(Set.of(a, b), new HashSet<>(dto.gems()));
        assertEquals(2, dto.gems().size());
    }

    @Test
    void toGameStateDto_noGems_givesEmptyList() {
        assertTrue(adapter.toGameStateDto("g-1", "EASY", simpleState()).gems().isEmpty());
    }

    // ---------- toGameStateDto: maze ----------

    @Test
    void toGameStateDto_mapsGridWithRowsByY_andColumnsByX() {
        // 3 wide, 2 high. Put a loophole at x=2, y=0 so we can see where it lands in the grid.
        Maze maze = mazeMock(3, 2);
        when(maze.cellAt(new Position(2, 0))).thenReturn(Cell.LOOPHOLE);
        when(maze.partnerOf(new Position(2, 0))).thenReturn(null);
        GameState state = stateWith(maze, List.of());

        GameStateDto.MazeDto mazeDto = adapter.toGameStateDto("g-1", "EASY", state).maze();

        assertEquals(3, mazeDto.width());
        assertEquals(2, mazeDto.height());
        assertEquals(2, mazeDto.cells().length, "one row per y");
        assertEquals(3, mazeDto.cells()[0].length, "one column per x");
        assertEquals(Cell.LOOPHOLE, mazeDto.cells()[0][2], "cells[y][x]");
        assertEquals(plainCell(), mazeDto.cells()[1][2]);
        assertEquals(plainCell(), mazeDto.cells()[0][0]);
    }

    @Test
    void toGameStateDto_loopholePair_isReportedOnce_notTwice() {
        Position a = new Position(0, 0);
        Position b = new Position(2, 1);
        Maze maze = mazeMock(3, 2);
        when(maze.cellAt(a)).thenReturn(Cell.LOOPHOLE);
        when(maze.cellAt(b)).thenReturn(Cell.LOOPHOLE);
        when(maze.partnerOf(a)).thenReturn(b);
        when(maze.partnerOf(b)).thenReturn(a);
        GameState state = stateWith(maze, List.of());

        List<List<Position>> pairs = adapter.toGameStateDto("g-1", "EASY", state).maze().loopholePairs();

        assertEquals(1, pairs.size(), "the pair a<->b must not appear again as b<->a");
        assertEquals(Set.of(a, b), new HashSet<>(pairs.get(0)));
    }

    @Test
    void toGameStateDto_twoSeparatePairs_areBothReported() {
        Position a1 = new Position(0, 0);
        Position a2 = new Position(2, 0);
        Position b1 = new Position(0, 1);
        Position b2 = new Position(2, 1);
        Maze maze = mazeMock(3, 2);
        for (Position p : List.of(a1, a2, b1, b2)) {
            when(maze.cellAt(p)).thenReturn(Cell.LOOPHOLE);
        }
        when(maze.partnerOf(a1)).thenReturn(a2);
        when(maze.partnerOf(a2)).thenReturn(a1);
        when(maze.partnerOf(b1)).thenReturn(b2);
        when(maze.partnerOf(b2)).thenReturn(b1);
        GameState state = stateWith(maze, List.of());

        List<List<Position>> pairs = adapter.toGameStateDto("g-1", "EASY", state).maze().loopholePairs();

        assertEquals(2, pairs.size());
    }

    @Test
    void toGameStateDto_loopholeWithoutPartner_isSkippedWithoutError() {
        Position lonely = new Position(1, 1);
        Maze maze = mazeMock(3, 2);
        when(maze.cellAt(lonely)).thenReturn(Cell.LOOPHOLE);
        when(maze.partnerOf(lonely)).thenReturn(null);
        GameState state = stateWith(maze, List.of());

        GameStateDto.MazeDto mazeDto = adapter.toGameStateDto("g-1", "EASY", state).maze();

        assertTrue(mazeDto.loopholePairs().isEmpty());
        assertEquals(Cell.LOOPHOLE, mazeDto.cells()[1][1], "the cell itself is still in the grid");
    }

    @Test
    void toGameStateDto_noLoopholes_givesEmptyPairs() {
        GameStateDto dto = adapter.toGameStateDto("g-1", "EASY", simpleState());

        assertTrue(dto.maze().loopholePairs().isEmpty());
    }

    @Test
    void toGameStateDto_loopholePairs_areUnmodifiable() {
        GameStateDto.MazeDto mazeDto = adapter.toGameStateDto("g-1", "EASY", simpleState()).maze();

        assertThrows(UnsupportedOperationException.class,
                () -> mazeDto.loopholePairs().add(List.of()));
    }

    // ---------- toGameStateDto: score ----------

    @Test
    void toGameStateDto_inProgress_hasNoScore() {
        // The DTO documents: "score ... or null while playing".
        GameState state = simpleState();

        assertNull(adapter.toGameStateDto("g-1", "EASY", state).score());
    }

    @Test
    void toGameStateDto_finishedGame_hasScoreMatchingTheState() {
        GameState state = simpleState();
        state.nextTurn();
        state.nextTurn();
        state.nextTurn();
        state.finish(GameStatus.WON);

        GameStateDto.ScoreDto score = adapter.toGameStateDto("g-1", "EASY", state).score();

        assertNotNull(score);
        assertEquals(3, score.turns());
        assertEquals(state.hero().lives(), score.livesRemaining());
        assertEquals(state.hero().gemsCollected(), score.gemsCollected());
        assertTrue(score.elapsedSeconds() >= 0);
    }

    // ---------- toGameStateDto: invalid inputs ----------

    @Test
    void toGameStateDto_blankOrNullGameId_throwsIllegalArgument() {
        GameState state = simpleState();

        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto(null, "EASY", state));
        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto("", "EASY", state));
        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto("   ", "EASY", state));
    }

    @Test
    void toGameStateDto_blankOrNullLevelId_throwsIllegalArgument() {
        GameState state = simpleState();

        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto("g-1", null, state));
        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto("g-1", "", state));
        assertThrows(IllegalArgumentException.class, () -> adapter.toGameStateDto("g-1", " ", state));
    }

    @Test
    void toGameStateDto_nullState_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> adapter.toGameStateDto("g-1", "EASY", null));
    }
}