package com.alexu.cse223.labyrinth.api.dto;

import java.time.Instant;

/**
 * Structured error payload returned by {@code @ExceptionHandler} for 400/404/409 responses.
 *
 * @param status HTTP status code
 * @param error short error label
 * @param message human-readable explanation
 * @param timestamp UTC timestamp of the error
 */
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        Instant timestamp
) {
}
