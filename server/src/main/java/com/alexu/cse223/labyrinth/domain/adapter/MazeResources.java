package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/**
 * Resolves maze definition files from the classpath or a file-system directory.
 *
 * <p>Adapters first look in their configured directory. When no directory is configured, the
 * classpath is searched first and the file system is used as a fallback. This lets production code
 * load packaged resources while tests can point an adapter at temporary files.
 */
final class MazeResources {

    private MazeResources() {
    }

    /**
     * Builds the file name for a maze id, appending the expected extension when absent.
     *
     * @param mazeId the caller-supplied maze identifier; must not be blank
     * @param extension the expected extension, including the leading dot
     * @return the resolved file name
     * @throws InvalidMazeException if {@code mazeId} is {@code null} or blank
     */
    static String fileName(String mazeId, String extension) {
        Objects.requireNonNull(extension, "extension");
        if (mazeId == null || mazeId.isBlank()) {
            throw new InvalidMazeException("Maze id must not be blank");
        }

        String name = mazeId.trim();
        if (!name.toLowerCase(Locale.ROOT).endsWith(extension.toLowerCase(Locale.ROOT))) {
            name += extension;
        }
        return name;
    }

    /**
     * Opens a maze definition.
     *
     * @param classLoader the class loader used for packaged resources; may be {@code null}
     * @param resourceDirectory the classpath directory containing the resources; may be {@code null}
     * @param directory the file-system directory to read from, or {@code null} to use the classpath
     * @param fileName the file name to open; must not be {@code null}
     * @return an open stream owned by the caller, never {@code null}
     * @throws InvalidMazeException if the file cannot be found or opened
     */
    static InputStream open(ClassLoader classLoader, String resourceDirectory, Path directory,
                            String fileName) {
        Objects.requireNonNull(fileName, "fileName");

        if (directory != null) {
            Path path = directory.resolve(fileName);
            try {
                return Files.newInputStream(path);
            } catch (IOException e) {
                throw new InvalidMazeException("Could not open maze file: " + path, e);
            }
        }

        String resourceName;
        String base = resourceDirectory == null ? "" : trimSlashes(resourceDirectory);
        if (base.isEmpty()) {
            resourceName = trimLeadingSlashes(fileName);
        } else {
            resourceName = base + "/" + trimLeadingSlashes(fileName);
        }

        ClassLoader loader = classLoader == null
                ? MazeResources.class.getClassLoader()
                : classLoader;
        InputStream stream = loader.getResourceAsStream(resourceName);
        if (stream != null) {
            return stream;
        }

        Path fallback = Path.of(resourceName);
        if (Files.isRegularFile(fallback)) {
            try {
                return Files.newInputStream(fallback);
            } catch (IOException e) {
                throw new InvalidMazeException("Could not open maze file: " + fallback, e);
            }
        }

        throw new InvalidMazeException("Maze file not found: " + resourceName);
    }

    private static String trimSlashes(String value) {
        String result = value.replace('\\', '/');
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String trimLeadingSlashes(String value) {
        String result = value.replace('\\', '/');
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        return result;
    }
}
