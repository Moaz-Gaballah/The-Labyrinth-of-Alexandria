package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.Cell;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Converts ASCII maze rows into immutable {@link Maze} instances.
 *
 * <p>Rows are read top to bottom and each character is mapped to a {@link Cell}. All rows must have
 * the same non-zero length. The supported symbols are:
 *
 * <table border="1">
 *   <caption>ASCII maze symbols</caption>
 *   <tr><th>Symbols</th><th>Cell</th></tr>
 *   <tr><td>{@code #}, block characters</td><td>{@link Cell#WALL}</td></tr>
 *   <tr><td>{@code .}, space, {@code _}, {@code F}</td><td>{@link Cell#FLOOR}</td></tr>
 *   <tr><td>{@code E}, {@code S}, {@code P}, {@code H}</td><td>{@link Cell#ENTRANCE}</td></tr>
 *   <tr><td>{@code X}, {@code G}</td><td>{@link Cell#EXIT}</td></tr>
 *   <tr><td>{@code W}, {@code O}</td><td>{@link Cell#WELL}</td></tr>
 *   <tr><td>{@code L}, {@code T}</td><td>{@link Cell#LOOPHOLE}</td></tr>
 * </table>
 *
 * <p>Unless explicit pairs are supplied, {@link Cell#LOOPHOLE} cells are paired in row-major order:
 * the first two form a pair, the next two form a pair, and so on. An odd number of loopholes is
 * therefore rejected.
 */
final class AsciiMazeParser {

    private AsciiMazeParser() {
    }

    /**
     * A pair of loophole positions.
     *
     * @param first one endpoint
     * @param second the other endpoint
     */
    record LoopholePair(Position first, Position second) {
    }

    /**
     * Parses rows and derives loophole pairs from the {@code L} cells in row-major order.
     *
     * @param rows the maze rows; must not be {@code null}
     * @return the parsed maze, never {@code null}
     * @throws InvalidMazeException if the rows are empty, ragged, or contain an unknown symbol
     */
    static Maze parse(List<String> rows) {
        return parse(rows, List.of());
    }

    /**
     * Parses rows using explicit loophole pairs.
     *
     * <p>When {@code explicitPairs} is empty, loophole cells are paired in row-major order. When
     * pairs are supplied, every endpoint is converted to a {@link Cell#LOOPHOLE} and every
     * {@code L} cell in the rows must belong to one of the supplied pairs.
     *
     * @param rows the maze rows; must not be {@code null}
     * @param explicitPairs the loophole pairs, or an empty list to derive them from the rows
     * @return the parsed maze, never {@code null}
     * @throws InvalidMazeException if the rows or pairs describe an invalid maze
     */
    static Maze parse(List<String> rows, List<LoopholePair> explicitPairs) {
        Objects.requireNonNull(rows, "rows");
        List<LoopholePair> pairs = explicitPairs == null ? List.of() : List.copyOf(explicitPairs);
        if (rows.isEmpty()) {
            throw new InvalidMazeException("Maze must contain at least one row");
        }

        int width = rows.get(0) == null ? -1 : rows.get(0).length();
        if (width <= 0) {
            throw new InvalidMazeException("Maze rows must contain at least one cell");
        }

        Cell[][] grid = new Cell[rows.size()][width];
        List<Position> derivedLoopholes = new ArrayList<>();

        for (int y = 0; y < rows.size(); y++) {
            String row = rows.get(y);
            if (row == null) {
                throw new InvalidMazeException("Maze row " + y + " must not be null");
            }
            if (row.length() != width) {
                throw new InvalidMazeException("Maze rows must have the same length: row " + y
                        + " has length " + row.length() + ", expected " + width);
            }

            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                Cell cell = cellFor(row.charAt(x), position);
                grid[y][x] = cell;
                if (cell == Cell.LOOPHOLE) {
                    derivedLoopholes.add(position);
                }
            }
        }

        Set<Position> paired = new HashSet<>();
        List<LoopholePair> effectivePairs = new ArrayList<>();
        for (LoopholePair pair : pairs) {
            if (pair == null) {
                throw new InvalidMazeException("Loophole pair must not be null");
            }
            Position first = requireInside(pair.first(), width, rows.size(), "loophole");
            Position second = requireInside(pair.second(), width, rows.size(), "loophole");
            if (first.equals(second)) {
                throw new InvalidMazeException(
                        "A loophole cannot be paired with itself: " + first);
            }
            if (grid[first.y()][first.x()] == Cell.WALL
                    || grid[second.y()][second.x()] == Cell.WALL) {
                throw new InvalidMazeException(
                        "Loophole endpoints must not be walls: " + first + ", " + second);
            }
            grid[first.y()][first.x()] = Cell.LOOPHOLE;
            grid[second.y()][second.x()] = Cell.LOOPHOLE;
            if (!paired.add(first) || !paired.add(second)) {
                throw new InvalidMazeException(
                        "A loophole may belong to only one pair: " + first + ", " + second);
            }
            effectivePairs.add(new LoopholePair(first, second));
        }

        if (!pairs.isEmpty()) {
            for (Position position : derivedLoopholes) {
                if (!paired.contains(position)) {
                    throw new InvalidMazeException(
                            "Loophole at " + position + " is not part of any pair");
                }
            }
        } else {
            if (derivedLoopholes.size() % 2 != 0) {
                throw new InvalidMazeException("Loopholes must be paired, but found "
                        + derivedLoopholes.size() + " loophole cells");
            }
            for (int i = 0; i < derivedLoopholes.size(); i += 2) {
                effectivePairs.add(new LoopholePair(derivedLoopholes.get(i),
                        derivedLoopholes.get(i + 1)));
            }
        }

        MazeBuilder builder = new MazeBuilder().size(width, rows.size());
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < width; x++) {
                builder.cell(new Position(x, y), grid[y][x]);
            }
        }
        for (LoopholePair pair : effectivePairs) {
            builder.loopholePair(pair.first(), pair.second());
        }
        return builder.build();
    }

    private static Cell cellFor(char symbol, Position position) {
        return switch (Character.toUpperCase(symbol)) {
            case '#', '\u2588', '\u2593', '\u25A0' -> Cell.WALL;
            case '.', ' ', '_', 'F' -> Cell.FLOOR;
            case 'E', 'S', 'P', 'H' -> Cell.ENTRANCE;
            case 'X', 'G' -> Cell.EXIT;
            case 'W', 'O' -> Cell.WELL;
            case 'L', 'T' -> Cell.LOOPHOLE;
            default -> throw new InvalidMazeException("Unknown maze symbol '" + symbol
                    + "' at " + position);
        };
    }

    private static Position requireInside(Position position, int width, int height, String what) {
        if (position == null) {
            throw new InvalidMazeException("Loophole position must not be null");
        }
        if (position.x() < 0 || position.x() >= width
                || position.y() < 0 || position.y() >= height) {
            throw new InvalidMazeException(what + " position is outside the " + width + "x"
                    + height + " maze: " + position);
        }
        return position;
    }
}
