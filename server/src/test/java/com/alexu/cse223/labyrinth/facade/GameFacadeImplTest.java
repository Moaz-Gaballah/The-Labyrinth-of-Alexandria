package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameFacadeImplTest {

    @Mock
    private GameEngine gameEngine;
    @Mock
    private GameRepository gameRepository;
    @Mock
    private HudProjector hudProjector;
    @Mock
    private LevelRegistry levelRegistry;
    @Mock
    private GameRegistry gameRegistry;

    private GameFacadeImpl facade;

    @BeforeEach
    void setUp() {
        facade = new GameFacadeImpl(gameEngine, gameRepository, hudProjector, levelRegistry, gameRegistry);
    }

    @Test
    void moveDelegatesToEngineAndSavesState() {
        GameState current = mock(GameState.class);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(current));
        when(gameRepository.save("g1", current)).thenReturn(current);

        GameState result = facade.move("g1", Direction.RIGHT);

        assertSame(current, result);
        verify(gameEngine).move(current, Direction.RIGHT);
        verify(gameRepository).save("g1", current);
    }

    @Test
    void getGameThrowsWhenMissing() {
        when(gameRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> facade.getGame("missing"));
    }

    @Test
    void getHudReturnsProjectedHudForExistingGame() {
        GameState current = mock(GameState.class);
        HudState expected = new HudState(3, new Position(1, 1), 0, 0, "EASY", 90.0);
        when(gameRepository.findById("g1")).thenReturn(Optional.of(current));
        when(hudProjector.state()).thenReturn(expected);

        HudState result = facade.getHud("g1");

        assertEquals(expected, result);
    }

    @Test
    void deleteGameRemovesExistingSession() {
        when(gameRepository.existsById("g1")).thenReturn(true);

        facade.deleteGame("g1");

        verify(gameRepository).deleteById("g1");
    }

    @Test
    void listMazesDelegatesToRegistry() {
        List<MazeInfo> mazes = List.of(new MazeInfo("maze1", "Catacombs", 15, 13));
        when(gameRegistry.listMazes()).thenReturn(mazes);

        assertEquals(mazes, facade.listMazes());
    }
}
