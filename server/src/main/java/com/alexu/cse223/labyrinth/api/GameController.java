package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.CreateGameRequest;
import com.alexu.cse223.labyrinth.api.dto.DomainEventDto;
import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequest;
import com.alexu.cse223.labyrinth.api.dto.MoveResponse;
import com.alexu.cse223.labyrinth.domain.adapter.HudAdapter;
import com.alexu.cse223.labyrinth.domain.events.EventLog;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing maze catalogue and game session endpoints under {@code /api}.
 *
 * <p>Delegates all game operations to {@link GameFacade} and converts domain responses via
 * {@link HudAdapter}.
 *
 * @see GameFacade
 * @see HudAdapter
 */
@RestController
@RequestMapping("/api")
public class GameController {

    private final GameFacade gameFacade;
    private final HudAdapter hudAdapter;
    private final EventLog eventLog;

    /**
     * Creates the controller wired with the game facade and DTO adapter.
     *
     * @param gameFacade facade entry point into the domain layer
     * @param hudAdapter adapter converting domain models to REST DTOs
     */
    public GameController(GameFacade gameFacade, HudAdapter hudAdapter) {
        this(gameFacade, hudAdapter, null);
    }

    @Autowired
    public GameController(
            GameFacade gameFacade,
            HudAdapter hudAdapter,
            @Autowired(required = false) EventLog eventLog
    ) {
        this.gameFacade = gameFacade;
        this.hudAdapter = hudAdapter;
        this.eventLog = eventLog;
    }

    /**
     * Lists all available mazes in the catalogue.
     *
     * @return list of {@link MazeInfo} entries
     */
    @GetMapping("/mazes")
    public List<MazeInfo> listMazes() {
        return gameFacade.listMazes();
    }

    /**
     * Starts a new game session and returns its initial state.
     *
     * @param request validated game creation parameters
     * @return initial {@link GameStateDto}
     */
    @PostMapping("/games")
    @ResponseStatus(HttpStatus.CREATED)
    public GameStateDto startGame(@Valid @RequestBody CreateGameRequest request) {
        String gameId = gameFacade.startGame(
                request.playerName(),
                request.mazeId(),
                request.level(),
                request.seed()
        );
        GameState state = gameFacade.getGame(gameId);
        return hudAdapter.toGameStateDto(gameId, request.level(), state);
    }

    /**
     * Retrieves the current state of an existing game session.
     *
     * @param id game session identifier
     * @return current {@link GameStateDto}
     */
    @GetMapping("/games/{id}")
    public GameStateDto getGame(@PathVariable String id) {
        GameState state = gameFacade.getGame(id);
        String levelId = gameFacade.getSessionConfig(id).levelId();
        return hudAdapter.toGameStateDto(id, levelId, state);
    }

    /**
     * Executes one hero move in the given game session.
     *
     * @param id game session identifier
     * @param request validated movement direction
     * @return {@link MoveResponse} containing the updated {@link GameStateDto} and turn events
     */
    @PostMapping("/games/{id}/moves")
    public MoveResponse move(@PathVariable String id, @Valid @RequestBody MoveRequest request) {
        if (eventLog != null) {
            eventLog.drain();
        }
        GameState state = gameFacade.move(id, request.direction());
        String levelId = gameFacade.getSessionConfig(id).levelId();
        GameStateDto dto = hudAdapter.toGameStateDto(id, levelId, state);
        List<DomainEventDto> events = (eventLog == null)
                ? List.of()
                : eventLog.drain().stream().map(GameController::toEventDto).toList();
        return new MoveResponse(dto, events);
    }

    private static DomainEventDto toEventDto(GameEvent event) {
        if (event instanceof HeroMoved e) {
            return new DomainEventDto("HeroMoved",
                    java.util.Map.of("from", e.from(), "to", e.to(), "turn", e.turn()));
        } else if (event instanceof LifeLost e) {
            return new DomainEventDto("LifeLost",
                    java.util.Map.of("respawn", e.respawn(), "livesLeft", e.livesLeft()));
        } else if (event instanceof GemCollected e) {
            return new DomainEventDto("GemCollected",
                    java.util.Map.of("gems", e.gems(), "livesLeft", e.livesLeft()));
        } else if (event instanceof TeleportedThroughLoophole e) {
            return new DomainEventDto("TeleportedThroughLoophole",
                    java.util.Map.of("from", e.from(), "to", e.to()));
        } else if (event instanceof GameEnded e) {
            return new DomainEventDto("GameEnded",
                    java.util.Map.of("won", e.won(), "turns", e.turns()));
        }
        return new DomainEventDto(event.getClass().getSimpleName(), java.util.Map.of());
    }

    /**
     * Retrieves the HUD snapshot for an existing game session.
     *
     * @param id game session identifier
     * @return current {@link HudDto}
     */
    @GetMapping("/games/{id}/hud")
    public HudDto getHud(@PathVariable String id) {
        HudState hud = gameFacade.getHud(id);
        GameState state = gameFacade.getGame(id);
        return hudAdapter.toHudDto(hud, state);
    }

    /**
     * Restarts an existing game session with its original maze, level, and seed.
     *
     * @param id game session identifier
     * @return reset {@link GameStateDto}
     */
    @PostMapping("/games/{id}/restart")
    public GameStateDto restart(@PathVariable String id) {
        GameState state = gameFacade.restart(id);
        String levelId = gameFacade.getSessionConfig(id).levelId();
        return hudAdapter.toGameStateDto(id, levelId, state);
    }

    /**
     * Deletes an existing game session.
     *
     * @param id game session identifier
     */
    @DeleteMapping("/games/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGame(@PathVariable String id) {
        gameFacade.deleteGame(id);
    }
}
