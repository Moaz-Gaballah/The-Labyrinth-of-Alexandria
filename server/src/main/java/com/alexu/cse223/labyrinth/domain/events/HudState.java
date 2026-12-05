package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Immutable snapshot of the player's HUD state.
 *
 * @param lives the remaining number of lives
 * @param position the hero's current position on the maze grid
 * @param turn the current turn number
 * @param gems the number of collected gems
 * @param levelId the identifier of the active level
 * @param bearing the clockwise compass bearing in degrees toward the nearest exit
 */
public record HudState(int lives, Position position, int turn,
                       int gems, String levelId, double bearing) {}
