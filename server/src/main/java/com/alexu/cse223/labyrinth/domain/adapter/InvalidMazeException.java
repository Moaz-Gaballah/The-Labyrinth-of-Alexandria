package com.alexu.cse223.labyrinth.domain.adapter;

/**
 * Signals that a maze definition is missing, malformed, or violates a maze invariant.
 *
 * <p>The adapter layer wraps low-level I/O and parsing failures in this exception so callers can
 * treat every unusable maze definition the same way.
 */
public class InvalidMazeException extends RuntimeException {

    /**
     * Creates an exception with a descriptive message.
     *
     * @param message the detail message
     */
    public InvalidMazeException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a descriptive message and an underlying cause.
     *
     * @param message the detail message
     * @param cause the original failure
     */
    public InvalidMazeException(String message, Throwable cause) {
        super(message, cause);
    }
}
