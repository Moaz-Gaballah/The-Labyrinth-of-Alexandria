package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Builds immutable {@link Maze} instances step by step.
 *
 * <p>The builder first needs a grid size, then any number of individual cells and bidirectional
 * loophole pairs. Cells that are never configured default to {@link Cell#WALL}, so callers only
 * need to describe the walkable parts of a maze.
 *
 * <p>Configuration calls may be made in any order; all positions are validated against the
 * configured size when {@link #build()} is called. A builder may be reused, and every call to
 * {@link #build()} produces an independent {@link Maze}.
 *
 * <p>This class is not thread-safe.
 *
 * @see Maze
 * @see Cell
 * @see Position
 */
public class MazeBuilder {

    private final Map<Position, Cell> cells = new HashMap<>();
    private final Map<Position, Position> loopholes = new HashMap<>();
    private int width = -1;
    private int height = -1;

    /**
     * Sets the dimensions of the maze to build.
     *
     * @param width the number of columns; must be positive
     * @param height the number of rows; must be positive
     * @return this builder, for chaining
     * @throws IllegalArgumentException if {@code width} or {@code height} is not positive
     */
    public MazeBuilder size(int width, int height) {
        if (width <= 0) {
            throw new IllegalArgumentException("width must be positive: " + width);
        }
        if (height <= 0) {
            throw new IllegalArgumentException("height must be positive: " + height);
        }
        this.width = width;
        this.height = height;
        return this;
    }

    /**
     * Sets the cell at the given position.
     *
     * <p>If the position was already configured, the new cell replaces the previous one. The
     * position is checked against the configured size by {@link #build()}.
     *
     * @param position the position to configure; must not be {@code null}
     * @param cell the cell type at {@code position}; must not be {@code null}
     * @return this builder, for chaining
     * @throws NullPointerException if {@code position} or {@code cell} is {@code null}
     */
    public MazeBuilder cell(Position position, Cell cell) {
        this.cells.put(Objects.requireNonNull(position, "position"),
                Objects.requireNonNull(cell, "cell"));
        return this;
    }

    /**
     * Registers a bidirectional loophole pair.
     *
     * <p>After {@link #build()}, the resulting maze teleports from {@code first} to {@code second}
     * and from {@code second} to {@code first}. Registering a position again replaces its previous
     * partner. The positions are checked against the configured size by {@link #build()}.
     *
     * @param first one endpoint of the pair; must not be {@code null}
     * @param second the other endpoint of the pair; must not be {@code null}
     * @return this builder, for chaining
     * @throws NullPointerException if {@code first} or {@code second} is {@code null}
     * @throws IllegalArgumentException if {@code first} and {@code second} are the same position
     */
    public MazeBuilder loopholePair(Position first, Position second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        if (first.equals(second)) {
            throw new IllegalArgumentException("loophole endpoints must be different");
        }
        this.loopholes.put(first, second);
        this.loopholes.put(second, first);
        return this;
    }

    /**
     * Builds a new immutable maze from the configured size, cells, and loophole pairs.
     *
     * <p>Unconfigured cells default to {@link Cell#WALL}.
     *
     * @return a new maze with the configured contents, never {@code null}
     * @throws IllegalStateException if no valid size has been configured
     * @throws IllegalArgumentException if a configured cell or loophole position lies outside the
     *     configured dimensions
     */
    public Maze build() {
        if (this.width <= 0 || this.height <= 0) {
            throw new IllegalStateException("size must be configured before building a maze");
        }

        Cell[][] grid = new Cell[this.height][this.width];
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                grid[y][x] = Cell.WALL;
            }
        }

        for (Map.Entry<Position, Cell> entry : this.cells.entrySet()) {
            Position position = entry.getKey();
            requireInBounds(position, "cell");
            grid[position.y()][position.x()] = entry.getValue();
        }

        for (Position position : this.loopholes.keySet()) {
            requireInBounds(position, "loophole");
        }

        return new Maze(grid, this.loopholes);
    }

    private void requireInBounds(Position position, String what) {
        if (position.x() < 0 || position.x() >= this.width
                || position.y() < 0 || position.y() >= this.height) {
            throw new IllegalArgumentException(
                    what + " position is outside the " + this.width + "x" + this.height
                            + " maze: " + position);
        }
    }
}
