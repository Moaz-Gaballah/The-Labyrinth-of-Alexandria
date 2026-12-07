package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;

import java.util.List;
import java.util.Objects;

/**
 * Adapts legacy ASCII text mazes to the domain {@link Maze} model.
 *
 * <p>The adapter uses a {@link LegacyTextReader} to read a {@code .txt} file and an
 * {@link AsciiMazeParser} to translate its symbols into cells. Loopholes are paired in row-major
 * order. Every loaded maze is checked by {@link MazeValidator} before it is returned.
 *
 * @see MazeSource
 * @see JsonMazeSource
 */
public class TextMazeAdapter implements MazeSource {

    private static final String EXTENSION = ".txt";

    private final LegacyTextReader reader;
    private final MazeValidator validator;

    /**
     * Creates an adapter that reads through the supplied legacy reader.
     *
     * @param reader the legacy reader; must not be {@code null}
     */
    public TextMazeAdapter(LegacyTextReader reader) {
        this(reader, new MazeValidator());
    }

    /**
     * Creates an adapter with an explicit validator.
     *
     * @param reader the legacy reader; must not be {@code null}
     * @param validator the validator applied to every loaded maze; must not be {@code null}
     */
    public TextMazeAdapter(LegacyTextReader reader, MazeValidator validator) {
        this.reader = Objects.requireNonNull(reader, "reader");
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    /**
     * Loads and validates a legacy text maze.
     *
     * @param mazeId the maze id, with or without the {@code .txt} extension; must not be blank
     * @return the parsed and validated maze, never {@code null}
     * @throws InvalidMazeException if the file is missing, malformed, or fails validation
     */
    @Override
    public Maze load(String mazeId) {
        String fileName = MazeResources.fileName(mazeId, EXTENSION);
        List<String> rows = this.reader.readLines(fileName);
        Maze maze = AsciiMazeParser.parse(rows);
        this.validator.validate(maze);
        return maze;
    }
}
