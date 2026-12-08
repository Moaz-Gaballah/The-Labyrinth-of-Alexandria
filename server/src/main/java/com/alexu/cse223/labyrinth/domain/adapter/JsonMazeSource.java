package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Loads mazes from JSON resources shipped in the {@code mazes} classpath directory.
 *
 * <p>The canonical format stores the grid as an array of symbol strings:
 *
 * <pre>{@code
 * {
 *   "name": "Example",
 *   "rows": [
 *     "#######",
 *     "#E...X#",
 *     "#######"
 *   ]
 * }
 * }</pre>
 *
 * <p>The {@code rows} array may also be named {@code grid}, {@code cells}, {@code layout},
 * {@code map}, {@code tiles}, or {@code maze}. Rows can be strings or arrays of
 * single-character strings / cell names. An empty
 * {@code loopholes} array is optional; when omitted, {@code L} cells are paired in row-major order.
 * Loopholes may also be declared explicitly:
 *
 * <pre>{@code
 * "loopholes": [
 *   { "from": [1, 1], "to": [5, 5] }
 * ]
 * }</pre>
 *
 * <p>Every loaded maze is checked by {@link MazeValidator} before it is returned.
 *
 * @see MazeSource
 * @see TextMazeAdapter
 */
public class JsonMazeSource implements MazeSource {

    private static final String DEFAULT_DIRECTORY = "mazes";
    private static final String EXTENSION = ".json";

    private final ObjectMapper mapper;
    private final ClassLoader classLoader;
    private final String resourceDirectory;
    private final Path directory;
    private final MazeValidator validator;

    /**
     * Creates a source that reads {@code .json} mazes from the {@code mazes} classpath directory.
     */
    public JsonMazeSource() {
        this(new ObjectMapper(), Thread.currentThread().getContextClassLoader(),
                DEFAULT_DIRECTORY, null, new MazeValidator());
    }

    /**
     * Creates a source that reads from the given classpath directory.
     *
     * @param resourceDirectory the classpath directory containing JSON mazes; must not be blank
     */
    public JsonMazeSource(String resourceDirectory) {
        this(new ObjectMapper(), Thread.currentThread().getContextClassLoader(),
                resourceDirectory, null, new MazeValidator());
    }

    /**
     * Creates a source that reads from the given file-system directory.
     *
     * @param directory the directory containing JSON mazes; must not be {@code null}
     */
    public JsonMazeSource(Path directory) {
        this(new ObjectMapper(), Thread.currentThread().getContextClassLoader(),
                null, Objects.requireNonNull(directory, "directory"), new MazeValidator());
    }

    /**
     * Creates a source with explicit resource resolution and validation settings.
     *
     * @param mapper the JSON mapper; must not be {@code null}
     * @param classLoader the class loader for classpath resources; may be {@code null}
     * @param resourceDirectory the classpath directory, or {@code null} when using a file directory
     * @param directory the file-system directory, or {@code null} to use the classpath
     * @param validator the validator applied to every loaded maze; must not be {@code null}
     */
    public JsonMazeSource(ObjectMapper mapper, ClassLoader classLoader, String resourceDirectory,
                          Path directory, MazeValidator validator) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.classLoader = classLoader;
        this.resourceDirectory = resourceDirectory;
        this.directory = directory;
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    /**
     * Loads and validates a JSON maze.
     *
     * @param mazeId the maze id, with or without the {@code .json} extension; must not be blank
     * @return the parsed and validated maze, never {@code null}
     * @throws InvalidMazeException if the file is missing, malformed, or fails validation
     */
    @Override
    public Maze load(String mazeId) {
        String fileName = MazeResources.fileName(mazeId, EXTENSION);
        JsonNode root;
        try (InputStream input = MazeResources.open(
                this.classLoader, this.resourceDirectory, this.directory, fileName)) {
            root = this.mapper.readTree(input);
        } catch (JsonProcessingException e) {
            throw new InvalidMazeException("Malformed JSON maze file: " + fileName, e);
        } catch (IOException e) {
            throw new InvalidMazeException("Could not read JSON maze file: " + fileName, e);
        }

        if (root == null || root.isNull() || root.isMissingNode()) {
            throw new InvalidMazeException("JSON maze file is empty: " + fileName);
        }

        List<String> rows = readRows(root, fileName);
        validateDeclaredSize(root, rows, fileName);
        List<AsciiMazeParser.LoopholePair> pairs = readLoopholePairs(root, fileName);

        Maze maze = AsciiMazeParser.parse(rows, pairs);
        this.validator.validate(maze);
        return maze;
    }

    private List<String> readRows(JsonNode root, String fileName) {
        JsonNode rowsNode = root.isArray() ? root : firstField(root,
                "rows", "grid", "cells", "layout", "map", "tiles", "maze");
        if (rowsNode == null || rowsNode.isNull()) {
            throw new InvalidMazeException(
                    "JSON maze must define a rows/grid/cells/layout/map field: " + fileName);
        }
        if (rowsNode.isTextual()) {
            String text = rowsNode.asText();
            List<String> rows = new ArrayList<>();
            for (String line : text.split("\\R", -1)) {
                rows.add(line);
            }
            if (!rows.isEmpty() && rows.get(rows.size() - 1).isEmpty()) {
                rows.remove(rows.size() - 1);
            }
            return rows;
        }
        if (!rowsNode.isArray()) {
            throw new InvalidMazeException(
                    "JSON maze rows must be an array or a string: " + fileName);
        }

        List<String> rows = new ArrayList<>();
        for (int i = 0; i < rowsNode.size(); i++) {
            rows.add(readRow(rowsNode.get(i), i, fileName));
        }
        return rows;
    }

    private String readRow(JsonNode rowNode, int rowIndex, String fileName) {
        if (rowNode.isTextual()) {
            return rowNode.asText();
        }
        if (!rowNode.isArray()) {
            throw new InvalidMazeException(
                    "JSON maze row " + rowIndex + " must be a string or an array: " + fileName);
        }

        StringBuilder row = new StringBuilder();
        for (JsonNode cellNode : rowNode) {
            String token = cellToken(cellNode);
            if (token.length() != 1) {
                throw new InvalidMazeException("JSON maze cell at row " + rowIndex
                        + " must be a single symbol, but was '" + token + "': " + fileName);
            }
            row.append(token);
        }
        return row.toString();
    }

    private String cellToken(JsonNode cellNode) {
        if (cellNode == null || cellNode.isNull()) {
            throw new InvalidMazeException("JSON maze cells must not be null");
        }
        if (cellNode.isTextual()) {
            String value = cellNode.asText();
            if (value.length() == 1) {
                return value;
            }
            return switch (value.toUpperCase(Locale.ROOT)) {
                case "WALL", "BLOCK" -> "#";
                case "FLOOR", "EMPTY", "PATH" -> ".";
                case "ENTRANCE", "START" -> "E";
                case "EXIT", "GOAL" -> "X";
                case "WELL", "HOLE" -> "W";
                case "LOOPHOLE", "PORTAL", "TELEPORT" -> "L";
                default -> value;
            };
        }
        throw new InvalidMazeException("JSON maze cells must be strings, but found "
                + cellNode.getNodeType());
    }

    private void validateDeclaredSize(JsonNode root, List<String> rows, String fileName) {
        if (!root.isObject() || rows.isEmpty()) {
            return;
        }

        Integer declaredWidth = optionalInt(root, "width", fileName);
        Integer declaredHeight = optionalInt(root, "height", fileName);
        int actualWidth = rows.get(0).length();
        int actualHeight = rows.size();

        if (declaredWidth != null && declaredWidth != actualWidth) {
            throw new InvalidMazeException("JSON maze declares width " + declaredWidth
                    + " but the rows have width " + actualWidth + ": " + fileName);
        }
        if (declaredHeight != null && declaredHeight != actualHeight) {
            throw new InvalidMazeException("JSON maze declares height " + declaredHeight
                    + " but the rows have height " + actualHeight + ": " + fileName);
        }
    }

    private List<AsciiMazeParser.LoopholePair> readLoopholePairs(JsonNode root, String fileName) {
        if (!root.isObject()) {
            return List.of();
        }

        JsonNode pairsNode = firstField(root, "loopholes", "portals", "teleports");
        if (pairsNode == null || pairsNode.isNull()) {
            return List.of();
        }
        if (!pairsNode.isArray()) {
            throw new InvalidMazeException(
                    "JSON maze loopholes must be an array: " + fileName);
        }

        List<AsciiMazeParser.LoopholePair> pairs = new ArrayList<>();
        for (JsonNode pairNode : pairsNode) {
            pairs.add(readLoopholePair(pairNode, fileName));
        }
        return pairs;
    }

    private AsciiMazeParser.LoopholePair readLoopholePair(JsonNode pairNode, String fileName) {
        if (pairNode.isArray()) {
            if (pairNode.size() == 2) {
                return new AsciiMazeParser.LoopholePair(
                        readPosition(pairNode.get(0), fileName),
                        readPosition(pairNode.get(1), fileName));
            }
            if (pairNode.size() == 4) {
                return new AsciiMazeParser.LoopholePair(
                        new Position(readInt(pairNode.get(0), "x1", fileName),
                                readInt(pairNode.get(1), "y1", fileName)),
                        new Position(readInt(pairNode.get(2), "x2", fileName),
                                readInt(pairNode.get(3), "y2", fileName)));
            }
            throw new InvalidMazeException("A JSON loophole pair must contain two positions or "
                    + "four coordinates: " + fileName);
        }

        if (pairNode.isObject()) {
            JsonNode from = firstField(pairNode, "from", "first", "a", "source");
            JsonNode to = firstField(pairNode, "to", "second", "b", "target");
            if (from != null && to != null) {
                return new AsciiMazeParser.LoopholePair(
                        readPosition(from, fileName), readPosition(to, fileName));
            }
            if (firstField(pairNode, "x1") != null && firstField(pairNode, "y1") != null
                    && firstField(pairNode, "x2") != null
                    && firstField(pairNode, "y2") != null) {
                return new AsciiMazeParser.LoopholePair(
                        new Position(readInt(pairNode.get("x1"), "x1", fileName),
                                readInt(pairNode.get("y1"), "y1", fileName)),
                        new Position(readInt(pairNode.get("x2"), "x2", fileName),
                                readInt(pairNode.get("y2"), "y2", fileName)));
            }
        }

        throw new InvalidMazeException("Malformed JSON loophole pair: " + pairNode);
    }

    private Position readPosition(JsonNode positionNode, String fileName) {
        if (positionNode == null || positionNode.isNull()) {
            throw new InvalidMazeException("JSON loophole position must not be null: " + fileName);
        }
        if (positionNode.isArray() && positionNode.size() == 2) {
            return new Position(readInt(positionNode.get(0), "x", fileName),
                    readInt(positionNode.get(1), "y", fileName));
        }
        if (positionNode.isObject()) {
            JsonNode x = firstField(positionNode, "x", "col", "column");
            JsonNode y = firstField(positionNode, "y", "row");
            if (x != null && y != null) {
                return new Position(readInt(x, "x", fileName), readInt(y, "y", fileName));
            }
        }
        throw new InvalidMazeException("A JSON position must be [x, y] or {x, y}: " + fileName);
    }

    private int readInt(JsonNode node, String field, String fileName) {
        if (node == null || !node.isIntegralNumber() || !node.canConvertToInt()) {
            throw new InvalidMazeException("JSON loophole " + field
                    + " must be an integer: " + fileName);
        }
        return node.intValue();
    }

    private Integer optionalInt(JsonNode root, String field, String fileName) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull()) {
            return null;
        }
        if (!node.isIntegralNumber() || !node.canConvertToInt()) {
            throw new InvalidMazeException("JSON maze " + field + " must be an integer: "
                    + fileName);
        }
        return node.intValue();
    }

    private JsonNode firstField(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && !value.isNull()) {
                return value;
            }
        }
        return null;
    }
}
