package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.domain.adapter.HudAdapter;
import com.alexu.cse223.labyrinth.domain.adapter.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.repository.SessionConfig;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MockMvc} slice tests for {@link GameController} and {@link GlobalExceptionHandler}.
 */
@WebMvcTest({GameController.class, GlobalExceptionHandler.class})
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameFacade gameFacade;

    @MockitoBean
    private HudAdapter hudAdapter;

    private static GameStateDto sampleGameStateDto(String gameId, String level) {
        Cell[][] cells = {{Cell.WALL, Cell.ENTRANCE, Cell.EXIT}};
        return new GameStateDto(
                gameId,
                "PLAYING",
                level,
                0,
                3,
                0,
                new Position(1, 0),
                List.of(new Position(2, 0)),
                List.of(),
                new GameStateDto.MazeDto(3, 1, cells, List.of()),
                5,
                null
        );
    }

    @Test
    void listMazes_returns200AndMazeArray() throws Exception {
        when(gameFacade.listMazes()).thenReturn(List.of(
                new MazeInfo("maze1", "Catacombs", 15, 11),
                new MazeInfo("maze2", "Burial Chamber", 19, 13)
        ));

        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("maze1"))
                .andExpect(jsonPath("$[1].name").value("Burial Chamber"));
    }

    @Test
    void startGame_validRequest_returns201AndGameStateDto() throws Exception {
        GameState state = mock(GameState.class);
        GameStateDto dto = sampleGameStateDto("g1", "EASY");

        when(gameFacade.startGame("Moaz", "maze1", "EASY", 42L)).thenReturn("g1");
        when(gameFacade.getGame("g1")).thenReturn(state);
        when(hudAdapter.toGameStateDto("g1", "EASY", state)).thenReturn(dto);

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerName": "Moaz",
                                  "mazeId": "maze1",
                                  "level": "EASY",
                                  "seed": 42
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").value("g1"))
                .andExpect(jsonPath("$.level").value("EASY"))
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.maxLives").value(5));
    }

    @Test
    void startGame_blankPlayerName_returns400ErrorBody() throws Exception {
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerName": "  ",
                                  "mazeId": "maze1",
                                  "level": "EASY"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void startGame_missingMaze_returns404ErrorBody() throws Exception {
        when(gameFacade.startGame("Moaz", "missing", "EASY", null))
                .thenThrow(new InvalidMazeException("Maze file not found: mazes/missing.json"));

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerName": "Moaz",
                                  "mazeId": "missing",
                                  "level": "EASY"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Maze file not found: mazes/missing.json"));
    }

    @Test
    void getGame_existingGame_returns200AndGameStateDto() throws Exception {
        GameState state = mock(GameState.class);
        GameStateDto dto = sampleGameStateDto("g1", "MEDIUM");

        when(gameFacade.getGame("g1")).thenReturn(state);
        when(gameFacade.getSessionConfig("g1"))
                .thenReturn(new SessionConfig("Moaz", "maze1", "MEDIUM", 10L));
        when(hudAdapter.toGameStateDto("g1", "MEDIUM", state)).thenReturn(dto);

        mockMvc.perform(get("/api/games/g1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("g1"))
                .andExpect(jsonPath("$.level").value("MEDIUM"));
    }

    @Test
    void getGame_unknownId_returns404ErrorBody() throws Exception {
        when(gameFacade.getGame("missing"))
                .thenThrow(new NoSuchElementException("Game not found: missing"));

        mockMvc.perform(get("/api/games/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Game not found: missing"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void move_validDirection_returns200AndMoveResponse() throws Exception {
        GameState state = mock(GameState.class);
        GameStateDto dto = sampleGameStateDto("g1", "EASY");

        when(gameFacade.move("g1", Direction.RIGHT)).thenReturn(state);
        when(gameFacade.getSessionConfig("g1"))
                .thenReturn(new SessionConfig("Moaz", "maze1", "EASY", 1L));
        when(hudAdapter.toGameStateDto("g1", "EASY", state)).thenReturn(dto);

        mockMvc.perform(post("/api/games/g1/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "direction": "RIGHT" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state.gameId").value("g1"))
                .andExpect(jsonPath("$.state.status").value("PLAYING"))
                .andExpect(jsonPath("$.events").isArray());
    }

    @Test
    void move_finishedGame_returns409ErrorBody() throws Exception {
        when(gameFacade.move("g1", Direction.UP))
                .thenThrow(new GameOverException("Game has already ended with status: WON"));

        mockMvc.perform(post("/api/games/g1/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "direction": "UP" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Game has already ended with status: WON"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void move_illegalMove_returns400ErrorBody() throws Exception {
        when(gameFacade.move("g1", Direction.LEFT))
                .thenThrow(new IllegalMoveException("Cannot move LEFT to (0, 1)"));

        mockMvc.perform(post("/api/games/g1/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "direction": "LEFT" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Cannot move LEFT to (0, 1)"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void move_invalidDirectionEnum_returns400ErrorBody() throws Exception {
        mockMvc.perform(post("/api/games/g1/moves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "direction": "DIAGONAL" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getHud_existingGame_returns200AndHudDto() throws Exception {
        HudState hudState = new HudState(3, new Position(1, 1), 4, 1, "HARD", 90.0);
        GameState state = mock(GameState.class);
        HudDto dto = new HudDto("PLAYING", 3, 5, new Position(1, 1), 4, 90.0, 1, "HARD");

        when(gameFacade.getHud("g1")).thenReturn(hudState);
        when(gameFacade.getGame("g1")).thenReturn(state);
        when(hudAdapter.toHudDto(hudState, state)).thenReturn(dto);

        mockMvc.perform(get("/api/games/g1/hud"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.lives").value(3))
                .andExpect(jsonPath("$.maxLives").value(5))
                .andExpect(jsonPath("$.bearingDegrees").value(90.0))
                .andExpect(jsonPath("$.level").value("HARD"));
    }

    @Test
    void restart_existingGame_returns200AndResetState() throws Exception {
        GameState state = mock(GameState.class);
        GameStateDto dto = sampleGameStateDto("g1", "EASY");

        when(gameFacade.restart("g1")).thenReturn(state);
        when(gameFacade.getSessionConfig("g1"))
                .thenReturn(new SessionConfig("Moaz", "maze1", "EASY", 42L));
        when(hudAdapter.toGameStateDto("g1", "EASY", state)).thenReturn(dto);

        mockMvc.perform(post("/api/games/g1/restart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("g1"))
                .andExpect(jsonPath("$.turn").value(0));
    }

    @Test
    void deleteGame_existingGame_returns204() throws Exception {
        mockMvc.perform(delete("/api/games/g1"))
                .andExpect(status().isNoContent());

        verify(gameFacade).deleteGame("g1");
    }
}
