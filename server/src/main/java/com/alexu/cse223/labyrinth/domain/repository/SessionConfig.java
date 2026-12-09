package com.alexu.cse223.labyrinth.domain.repository;

/**
 * Immutable configuration metadata captured when a game session is created.
 *
 * @param playerName player display name
 * @param mazeId identifier of the maze template
 * @param levelId identifier of the difficulty level
 * @param seed RNG seed used for deterministic replay
 */
public record SessionConfig(String playerName, String mazeId, String levelId, long seed) {
}
