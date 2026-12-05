package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.Set;

/**
 * Immutable context passed to {@link EnemyMovementStrategy} implementations when choosing an
 * enemy's next move.
 *
 * @param maze the maze view used to check tile walkability
 * @param hero the hero's current position
 * @param occupied the set of positions currently occupied and unavailable for movement
 * @param random the randomness source for tie-breaking or random moves
 */
public record MovementContext(MazeView maze, Position hero,
                              Set<Position> occupied, RandomSource random) {}
