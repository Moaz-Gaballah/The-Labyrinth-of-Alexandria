package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Validates that a maze satisfies the invariants required by a playable game.
 *
 * <p>A valid maze contains exactly one entrance, at least one exit, and every exit can be reached
 * from the entrance. Reachability considers the four cardinal neighbours and respects walls. When
 * the search reaches a loophole, its partner is reached as well because a loophole teleports the
 * hero.
 *
 * @see Maze
 * @see InvalidMazeException
 */
public class MazeValidator {

    /**
     * Validates the supplied maze.
     *
     * @param maze the maze to validate; must not be {@code null}
     * @throws InvalidMazeException if the maze has no entrance, more than one entrance, no exits,
     *     or an exit that cannot be reached from the entrance
     * @throws NullPointerException if {@code maze} is {@code null}
     */
    public void validate(Maze maze) {
        Objects.requireNonNull(maze, "maze");

        Position entrance = findEntrance(maze);
        List<Position> exits = maze.exits();
        if (exits.isEmpty()) {
            throw new InvalidMazeException("Maze must contain at least one exit");
        }

        Set<Position> reachable = reachableFrom(maze, entrance);
        List<Position> unreachable = new ArrayList<>();
        for (Position exit : exits) {
            if (!reachable.contains(exit)) {
                unreachable.add(exit);
            }
        }
        if (!unreachable.isEmpty()) {
            throw new InvalidMazeException("Exit(s) cannot be reached from the entrance "
                    + entrance + ": " + unreachable);
        }
    }

    private Position findEntrance(Maze maze) {
        Position entrance = null;
        int count = 0;
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position position = new Position(x, y);
                if (maze.cellAt(position) == Cell.ENTRANCE) {
                    count++;
                    if (entrance == null) {
                        entrance = position;
                    }
                }
            }
        }

        if (count != 1) {
            throw new InvalidMazeException(
                    "Maze must contain exactly one entrance, found " + count);
        }
        return entrance;
    }

    private Set<Position> reachableFrom(Maze maze, Position start) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.removeFirst();
            for (Direction direction : Direction.values()) {
                Position next = step(current, direction);
                if (maze.contains(next)
                        && maze.cellAt(next) != Cell.WALL
                        && visited.add(next)) {
                    queue.addLast(next);
                }
            }

            if (maze.cellAt(current) == Cell.LOOPHOLE) {
                Position partner = maze.partnerOf(current);
                if (partner != null && maze.contains(partner)
                        && maze.cellAt(partner) != Cell.WALL
                        && visited.add(partner)) {
                    queue.addLast(partner);
                }
            }
        }
        return visited;
    }

    private Position step(Position position, Direction direction) {
        return switch (direction) {
            case UP -> new Position(position.x(), position.y() - 1);
            case DOWN -> new Position(position.x(), position.y() + 1);
            case LEFT -> new Position(position.x() - 1, position.y());
            case RIGHT -> new Position(position.x() + 1, position.y());
        };
    }
}
