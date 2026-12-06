package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reads the legacy line-oriented text files that predate the JSON maze format.
 *
 * <p>By default the reader looks in the {@code mazes} classpath directory. A file-system directory
 * can be supplied instead, which is useful for tests and for loading mazes from disk. Lines are
 * returned in file order with their line terminators removed and UTF-8 decoding.
 */
public class LegacyTextReader {

    private static final String DEFAULT_DIRECTORY = "mazes";

    private final ClassLoader classLoader;
    private final String resourceDirectory;
    private final Path directory;

    /**
     * Creates a reader that resolves files from the {@code mazes} classpath directory.
     */
    public LegacyTextReader() {
        this(Thread.currentThread().getContextClassLoader(), DEFAULT_DIRECTORY, null);
    }

    /**
     * Creates a reader that resolves files from the given classpath directory.
     *
     * @param resourceDirectory the classpath directory containing text mazes; must not be blank
     */
    public LegacyTextReader(String resourceDirectory) {
        this(Thread.currentThread().getContextClassLoader(), resourceDirectory, null);
    }

    /**
     * Creates a reader that resolves files from the given file-system directory.
     *
     * @param directory the directory containing text mazes; must not be {@code null}
     */
    public LegacyTextReader(Path directory) {
        this(Thread.currentThread().getContextClassLoader(), null,
                Objects.requireNonNull(directory, "directory"));
    }

    /**
     * Creates a reader with explicit resource resolution settings.
     *
     * @param classLoader the class loader for classpath resources; may be {@code null}
     * @param resourceDirectory the classpath directory; may be {@code null} when a directory is set
     * @param directory the file-system directory, or {@code null} to use the classpath
     */
    public LegacyTextReader(ClassLoader classLoader, String resourceDirectory, Path directory) {
        this.classLoader = classLoader;
        this.resourceDirectory = resourceDirectory;
        this.directory = directory;
    }

    /**
     * Reads all lines from a legacy text maze file.
     *
     * @param fileName the file name, relative to the configured directory; must not be blank
     * @return an unmodifiable list of lines in file order, never {@code null}
     * @throws InvalidMazeException if the file is missing or cannot be read
     */
    public List<String> readLines(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new InvalidMazeException("Maze file name must not be blank");
        }

        try (InputStream input = MazeResources.open(
                this.classLoader, this.resourceDirectory, this.directory, fileName.trim());
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            List<String> lines = new ArrayList<>(reader.lines().toList());
            if (!lines.isEmpty()) {
                String first = lines.get(0);
                if (!first.isEmpty() && first.charAt(0) == '\uFEFF') {
                    lines.set(0, first.substring(1));
                }
            }
            return List.copyOf(lines);
        } catch (IOException | UncheckedIOException e) {
            throw new InvalidMazeException("Could not read maze file: " + fileName, e);
        }
    }
}
