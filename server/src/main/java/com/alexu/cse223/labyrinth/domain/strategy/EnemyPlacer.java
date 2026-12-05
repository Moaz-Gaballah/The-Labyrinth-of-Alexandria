package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Selects initial spawn positions for enemies in a maze.
 */
public class EnemyPlacer {

    private static final int MIN_DISTANCE_FROM_ENTRANCE = 4;

    /**
     * Chooses distinct enemy spawn positions from eligible floor cells.
     *
     * <p>A cell is eligible if it is enemy-walkable, is not an exit, and is at a Manhattan
     * distance of at least {@code 4} from the maze entrance.
     *
     * @param maze the maze view to inspect; must not be {@code null}
     * @param count the number of enemy positions to select; must be non-negative
     * @param random the randomness source used to sample positions; must not be {@code null}
     * @return a list of {@code count} distinct spawn positions, never {@code null}
     * @throws IllegalArgumentException if {@code count} is negative or fewer than {@code count}
     *         eligible cells exist
     * @throws NullPointerException if {@code maze} or {@code random} is {@code null}
     */
    public List<Position> choosePositions(MazeView maze, int count, RandomSource random) {
        if (count < 0) {
            throw new IllegalArgumentException("Enemy count must not be negative: " + count);
        }

        Position entrance = maze.entrance();
        List<Position> exits = maze.exits();
        List<Position> candidates = new ArrayList<>();
        for (Position cell : maze.floorCells()) {
            if (maze.isEnemyWalkable(cell)
                    && !exits.contains(cell)
                    && manhattan(cell, entrance) >= MIN_DISTANCE_FROM_ENTRANCE) {
                candidates.add(cell);
            }
        }

        if (candidates.size() < count) {
            throw new IllegalArgumentException("Cannot place " + count
                    + " enemies: only " + candidates.size() + " suitable cells");
        }

        List<Position> chosen = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int index = random.nextInt(candidates.size());
            chosen.add(candidates.remove(index));
        }
        return chosen;
    }

    private static int manhattan(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }
}