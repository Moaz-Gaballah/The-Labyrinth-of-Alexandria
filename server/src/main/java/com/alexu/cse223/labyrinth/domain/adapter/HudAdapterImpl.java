package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

/**
 * Default {@link HudAdapter} implementation mapping domain {@link GameState} and
 * {@link HudState} snapshots into REST DTOs expected by the Angular client.
 *
 * @see HudAdapter
 * @see HudDto
 * @see GameStateDto
 */
@Component
public class HudAdapterImpl implements HudAdapter {

    /**
     * {@inheritDoc}
     *
     * @param hudState event-projected HUD state; must not be {@code null}
     * @param gameState current game state; must not be {@code null}
     * @return API {@link HudDto}
     * @throws NullPointerException if {@code hudState} or {@code gameState} is {@code null}
     */
    @Override
    public HudDto toHudDto(HudState hudState, GameState gameState) {
        Objects.requireNonNull(hudState, "hudState must not be null");
        Objects.requireNonNull(gameState, "gameState must not be null");

        return new HudDto(
                gameState.status().name(),
                hudState.lives(),
                Hero.MAX_LIVES,
                hudState.position(),
                hudState.turn(),
                hudState.bearing(),
                hudState.gems(),
                hudState.levelId()
        );
    }

    /**
     * {@inheritDoc}
     *
     * @param gameId non-blank session identifier
     * @param levelId non-blank active difficulty level identifier
     * @param state domain game state; must not be {@code null}
     * @return API {@link GameStateDto}
     * @throws IllegalArgumentException if {@code gameId} or {@code levelId} is {@code null}/blank
     * @throws NullPointerException if {@code state} is {@code null}
     */
    @Override
    public GameStateDto toGameStateDto(String gameId, String levelId, GameState state) {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("gameId must not be blank");
        }
        if (levelId == null || levelId.isBlank()) {
            throw new IllegalArgumentException("levelId must not be blank");
        }
        Objects.requireNonNull(state, "state must not be null");

        List<Position> enemyPositions = state.enemies().stream()
                .map(Enemy::position)
                .toList();

        List<Position> gemPositions = state.gems().stream()
                .map(Gem::position)
                .toList();

        GameStateDto.ScoreDto score = (state.status() == GameStatus.IN_PROGRESS)
                ? null
                : new GameStateDto.ScoreDto(
                state.hero().gemsCollected(),
                state.turn(),
                state.hero().lives(),
                state.elapsed(Instant.now()).getSeconds()
        );


        return new GameStateDto(
                gameId,
                state.status().name(),
                levelId,
                state.turn(),
                state.hero().lives(),
                state.hero().gemsCollected(),
                state.hero().position(),
                enemyPositions,
                gemPositions,
                toMazeDto(state.maze()),
                Hero.MAX_LIVES,
                score
        );
    }

    private GameStateDto.MazeDto toMazeDto(Maze maze) {
        int width = maze.width();
        int height = maze.height();
        Cell[][] cells = new Cell[height][width];
        List<List<Position>> loopholePairs = new ArrayList<>();
        Set<Position> seenLoopholes = new HashSet<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position pos = new Position(x, y);
                Cell cell = maze.cellAt(pos);
                cells[y][x] = cell;

                if (cell == Cell.LOOPHOLE && !seenLoopholes.contains(pos)) {
                    Position partner = maze.partnerOf(pos);
                    if (partner != null) {
                        loopholePairs.add(List.of(pos, partner));
                        seenLoopholes.add(pos);
                        seenLoopholes.add(partner);
                    }
                }
            }
        }

        return new GameStateDto.MazeDto(width, height, cells, List.copyOf(loopholePairs));
    }
}
