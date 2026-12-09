package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represents an immutable rectangular labyrinth grid with paired loopholes.
 *
 * <p>The grid uses row-major indexing: {@code grid[y][x]}, where {@code x} is the column and
 * {@code y} is the row. The constructor copies the supplied grid and loophole map, so later
 * changes to the input arrays or map do not affect this instance.
 *
 * <p>The class is immutable after construction and can therefore be shared between threads.
 *
 * @see MazeView
 * @see Cell
 * @see Position
 */
public class Maze implements MazeView {

    private final Cell[][] grid;
    private final Map<Position, Position> loopholes;
    private final int width;
    private final int height;
    private final Position entrance;
    private final List<Position> exits;
    private final List<Position> floorCells;

    /**
     * Creates a maze from a grid and a bidirectional loophole mapping.
     *
     * <p>The constructor scans the grid once to cache the entrance, exits, and floor cells in
     * row-major order.
     *
     * @param grid a non-empty rectangular grid; must not be {@code null} and must not contain
     *     {@code null} rows or cells
     * @param loopholes a bidirectional mapping of loophole positions to their partners; may be
     *     {@code null}, which is treated as an empty map
     * @throws IllegalArgumentException if {@code grid} has no rows, a row has no columns, or the
     *     rows have different lengths
     * @throws NullPointerException if {@code grid}, a row, or a cell is {@code null}, or if
     *     {@code loopholes} contains a {@code null} key or value
     */
    public Maze(Cell[][] grid, Map<Position, Position> loopholes) {
        Objects.requireNonNull(grid, "grid");
        if (grid.length == 0) {
            throw new IllegalArgumentException("grid must have at least one row");
        }

        Cell[] firstRow = Objects.requireNonNull(grid[0], "grid row 0");
        int columns = firstRow.length;
        if (columns == 0) {
            throw new IllegalArgumentException("grid rows must have at least one column");
        }

        Cell[][] copiedGrid = new Cell[grid.length][columns];
        List<Position> foundExits = new ArrayList<>();
        List<Position> foundFloorCells = new ArrayList<>();
        Position foundEntrance = null;

        for (int y = 0; y < grid.length; y++) {
            Cell[] row = Objects.requireNonNull(grid[y], "grid row " + y);
            if (row.length != columns) {
                throw new IllegalArgumentException(
                        "grid must be rectangular: row " + y + " has length " + row.length
                                + ", expected " + columns);
            }

            copiedGrid[y] = new Cell[columns];
            for (int x = 0; x < columns; x++) {
                Cell cell = Objects.requireNonNull(row[x], "grid cell at (" + x + ", " + y + ")");
                copiedGrid[y][x] = cell;

                Position position = new Position(x, y);
                switch (cell) {
                    case ENTRANCE -> {
                        if (foundEntrance == null) {
                            foundEntrance = position;
                        }
                    }
                    case EXIT -> foundExits.add(position);
                    case FLOOR -> foundFloorCells.add(position);
                    default -> {
                        // WALL, WELL and LOOPHOLE are not cached as exits/floor/entrance.
                    }
                }
            }
        }

        this.grid = copiedGrid;
        this.width = columns;
        this.height = grid.length;
        this.loopholes = Map.copyOf(loopholes == null ? Map.of() : loopholes);
        this.entrance = foundEntrance;
        this.exits = List.copyOf(foundExits);
        this.floorCells = List.copyOf(foundFloorCells);
    }

    /**
     * Returns the number of columns in the maze.
     *
     * @return the width, always positive
     */
    public int width() {
        return this.width;
    }

    /**
     * Returns the number of rows in the maze.
     *
     * @return the height, always positive
     */
    public int height() {
        return this.height;
    }

    /**
     * Returns whether the given position lies inside the maze bounds.
     *
     * @param position the position to test; may be {@code null}
     * @return {@code true} if {@code position} is non-null, its column is in
     *     {@code [0, width)}, and its row is in {@code [0, height)}; otherwise {@code false}
     */
    public boolean contains(Position position) {
        return position != null
                && position.x() >= 0 && position.x() < this.width
                && position.y() >= 0 && position.y() < this.height;
    }

    /**
     * Returns the cell at the given position.
     *
     * @param position the position to inspect; must not be {@code null}
     * @return the cell at {@code position}, never {@code null}
     * @throws IllegalArgumentException if {@code position} is {@code null} or outside the maze
     */
    public Cell cellAt(Position position) {
        if (!contains(position)) {
            throw new IllegalArgumentException("Position is outside the maze: " + position);
        }
        return this.grid[position.y()][position.x()];
    }

    /**
     * Returns the position paired with the given loophole, if a pairing exists.
     *
     * @param loophole the loophole position to query; must not be {@code null}
     * @return the paired position, or {@code null} if no pairing exists
     * @throws NullPointerException if {@code loophole} is {@code null}
     */
    public Position partnerOf(Position loophole) {
        Objects.requireNonNull(loophole, "loophole");
        return this.loopholes.get(loophole);
    }

    /**
     * Returns whether an enemy may enter the given position.
     *
     * <p>A position is walkable when it lies inside the maze and is not a {@link Cell#WALL}.
     *
     * @param position the position to test; may be {@code null}
     * @return {@code true} if the position is in bounds and not a wall, otherwise {@code false}
     */
    @Override
    public boolean isEnemyWalkable(Position position) {
        if (!contains(position)) {
            return false;
        }
        Cell cell = cellAt(position);
        return cell != Cell.WALL && cell != Cell.WELL && cell != Cell.LOOPHOLE;
    }

    /**
     * Returns all floor positions in row-major order.
     *
     * @return an unmodifiable list of floor positions, never {@code null}
     */
    @Override
    public List<Position> floorCells() {
        return this.floorCells;
    }

    /**
     * Returns the maze's entrance position.
     *
     * <p>If the grid contains more than one entrance, the first one encountered in row-major
     * order is returned.
     *
     * @return the cached entrance position, never {@code null}
     * @throws IllegalStateException if the maze has no entrance
     */
    @Override
    public Position entrance() {
        if (this.entrance == null) {
            throw new IllegalStateException("Maze has no entrance");
        }
        return this.entrance;
    }

    /**
     * Returns all exit positions in row-major order.
     *
     * @return an unmodifiable list of exit positions, never {@code null}
     */
    @Override
    public List<Position> exits() {
        return this.exits;
    }
}
