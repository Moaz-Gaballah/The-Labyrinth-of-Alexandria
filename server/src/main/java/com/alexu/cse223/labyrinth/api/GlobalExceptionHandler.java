package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ApiErrorResponse;
import com.alexu.cse223.labyrinth.domain.adapter.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.engine.GameOverException;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Translates domain and validation exceptions into structured {@link ApiErrorResponse} payloads
 * with appropriate HTTP status codes (400, 404, 409).
 *
 * @see ApiErrorResponse
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles illegal moves, invalid arguments, bean validation failures, and malformed JSON.
     *
     * @param ex the thrown exception
     * @return structured 400 Bad Request {@link ApiErrorResponse}
     */
    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalMoveException.class,
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(Exception ex) {
        return new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                extractBadRequestMessage(ex),
                Instant.now()
        );
    }

    /**
     * Handles missing game sessions, missing configurations, and missing maze files.
     *
     * @param ex the thrown exception
     * @return structured 404 Not Found {@link ApiErrorResponse}
     */
    @ExceptionHandler({
            NoSuchElementException.class,
            InvalidMazeException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(Exception ex) {
        return new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                Instant.now()
        );
    }

    /**
     * Handles moves attempted on a game that has already ended (WON or LOST).
     *
     * @param ex the thrown {@link GameOverException}
     * @return structured 409 Conflict {@link ApiErrorResponse}
     */
    @ExceptionHandler(GameOverException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleConflict(GameOverException ex) {
        return new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                Instant.now()
        );
    }

    private static String extractBadRequestMessage(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException validationEx) {
            String details = validationEx.getBindingResult().getFieldErrors().stream()
                    .map(err -> err.getField() + ": " + err.getDefaultMessage())
                    .collect(Collectors.joining("; "));
            return details.isBlank() ? "Validation failed" : details;
        }
        if (ex instanceof HttpMessageNotReadableException) {
            return "Malformed request body or invalid field value";
        }
        return ex.getMessage();
    }
}
