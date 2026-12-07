package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class MazeValidatorTest {

    private final MazeValidator validator = new MazeValidator();

    @Test
    void acceptsValidMazeWithOneEntranceAndReachableExit() {
        Maze maze = new MazeBuilder()
                .size(4, 2)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), FLOOR)
                .cell(new Position(2, 0), WELL)
                .cell(new Position(3, 1), EXIT)
                .cell(new Position(3, 0), FLOOR)
                .build();

        assertDoesNotThrow(() -> validator.validate(maze));
    }

    @Test
    void throwsWhenEntranceCountIsNotOne() {
        Maze noEntrance = new MazeBuilder()
                .size(2, 1)
                .cell(new Position(0, 0), FLOOR)
                .cell(new Position(1, 0), EXIT)
                .build();
        Maze twoEntrances = new MazeBuilder()
                .size(3, 1)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), ENTRANCE)
                .cell(new Position(2, 0), EXIT)
                .build();

        assertThrows(InvalidMazeException.class, () -> validator.validate(noEntrance));
        assertThrows(InvalidMazeException.class, () -> validator.validate(twoEntrances));
    }

    @Test
    void throwsWhenNoExitIsReachableFromEntrance() {
        Maze maze = new MazeBuilder()
                .size(3, 1)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), WALL)
                .cell(new Position(2, 0), EXIT)
                .build();

        assertThrows(InvalidMazeException.class, () -> validator.validate(maze));
    }

    @Test
    void throwsWhenMazeHasNoExit() {
        Maze maze = new MazeBuilder()
                .size(2, 1)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), FLOOR)
                .build();

        assertThrows(InvalidMazeException.class, () -> validator.validate(maze));
    }

    @Test
    void acceptsExitReachableThroughLoophole() {
        Position first = new Position(3, 0);
        Position second = new Position(3, 2);
        Maze maze = new MazeBuilder()
                .size(5, 3)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), FLOOR)
                .cell(new Position(2, 0), FLOOR)
                .cell(first, LOOPHOLE)
                .cell(new Position(0, 2), EXIT)
                .cell(new Position(1, 2), FLOOR)
                .cell(new Position(2, 2), FLOOR)
                .cell(second, LOOPHOLE)
                .loopholePair(first, second)
                .build();

        assertDoesNotThrow(() -> validator.validate(maze));
    }

    @Test
    void rejectsNullMaze() {
        assertThrows(NullPointerException.class, () -> validator.validate(null));
    }

    @Test
    void reportsFirstEntranceWhenGridIsBuiltDirectly() {
        Maze maze = new Maze(new com.alexu.cse223.labyrinth.domain.model.Cell[][]{
                {ENTRANCE, FLOOR, EXIT}
        }, Map.of());

        assertDoesNotThrow(() -> validator.validate(maze));
        assertEquals(new Position(0, 0), maze.entrance());
    }
}
