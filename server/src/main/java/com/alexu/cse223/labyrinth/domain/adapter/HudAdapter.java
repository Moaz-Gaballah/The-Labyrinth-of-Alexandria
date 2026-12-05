package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.domain.events.HudState;
import com.alexu.cse223.labyrinth.domain.model.GameState;

/**
 * Adapter contract converting domain models ({@link GameState}, {@link HudState})
 * into REST-layer DTOs expected by the Angular client.
 */
public interface HudAdapter {

    /**
     * Converts a domain {@link HudState} and {@link GameState} into a {@link HudDto}.
     *
     * @param hudState event-projected HUD state
     * @param gameState current game state
     * @return API {@link HudDto}
     */
    HudDto toHudDto(HudState hudState, GameState gameState);

    /**
     * Converts a domain {@link GameState} into a {@link GameStateDto}.
     *
     * @param gameId session identifier
     * @param levelId active difficulty level identifier
     * @param state domain game state
     * @return API {@link GameStateDto}
     */
    GameStateDto toGameStateDto(String gameId, String levelId, GameState state);
}
