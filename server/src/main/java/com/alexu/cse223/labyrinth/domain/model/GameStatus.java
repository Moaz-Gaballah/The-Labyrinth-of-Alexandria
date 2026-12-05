package com.alexu.cse223.labyrinth.domain.model;

/**
 * Represents the lifecycle state of a game session.
 *
 * <p>The constants are:
 * <ul>
 *   <li>{@link #IN_PROGRESS}: the game is running and accepts moves.</li>
 *   <li>{@link #WON}: the hero reached an exit.</li>
 *   <li>{@link #LOST}: the hero lost the last life.</li>
 * </ul>
 *
 * <p>A session starts in {@link #IN_PROGRESS} and ends in either {@link #WON} or
 * {@link #LOST}.
 *
 * @see GameState
 */
public enum GameStatus { IN_PROGRESS, WON, LOST }
