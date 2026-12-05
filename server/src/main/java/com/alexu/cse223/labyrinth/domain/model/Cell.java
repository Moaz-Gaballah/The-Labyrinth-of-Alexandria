package com.alexu.cse223.labyrinth.domain.model;

/**
 * Defines the terrain and feature types of a single tile in a {@link Maze}.
 *
 * <p>The constants have the following gameplay meaning:
 * <ul>
 *   <li>{@link #WALL}: impassable for both the hero and enemies.</li>
 *   <li>{@link #FLOOR}: normal walkable tile and a valid target for gem spawning and enemy
 *       placement.</li>
 *   <li>{@link #ENTRANCE}: the hero's starting tile; a validated maze has exactly one entrance.
 *       The hero also respawns here after falling into a well.</li>
 *   <li>{@link #EXIT}: the goal tile; entering it wins the game.</li>
 *   <li>{@link #WELL}: a trap that costs the hero one life and returns the hero to the
 *       entrance.</li>
 *   <li>{@link #LOOPHOLE}: a portal that teleports the hero to its paired loophole without
 *       triggering the partner on the same turn.</li>
 * </ul>
 *
 * @see Maze
 * @see Maze#cellAt(Position)
 */
public enum Cell { WALL, FLOOR, ENTRANCE, EXIT, WELL, LOOPHOLE }
