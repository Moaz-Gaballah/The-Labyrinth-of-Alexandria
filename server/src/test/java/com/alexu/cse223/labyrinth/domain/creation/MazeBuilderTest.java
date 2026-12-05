package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class MazeBuilderTest {

    @Test
    void buildsMazeWithSpecifiedDimensionsAndCells() {
        Maze maze = new MazeBuilder()
                .size(3, 2)
                .cell(new Position(0, 0), ENTRANCE)
                .cell(new Position(1, 0), FLOOR)
                .cell(new Position(2, 1), EXIT)
                .build();

        assertEquals(3, maze.width());
        assertEquals(2, maze.height());
        assertEquals(ENTRANCE, maze.cellAt(new Position(0, 0)));
        assertEquals(FLOOR, maze.cellAt(new Position(1, 0)));
        assertEquals(EXIT, maze.cellAt(new Position(2, 1)));
        assertEquals(new Position(0, 0), maze.entrance());
        assertEquals(List.of(new Position(2, 1)), maze.exits());
        assertEquals(List.of(new Position(1, 0)), maze.floorCells());
    }

    @Test
    void leavesUnspecifiedCellsAsWalls() {
        Maze maze = new MazeBuilder()
                .size(2, 2)
                .cell(new Position(1, 1), ENTRANCE)
                .build();

        assertEquals(WALL, maze.cellAt(new Position(0, 0)));
        assertEquals(WALL, maze.cellAt(new Position(1, 0)));
        assertEquals(WALL, maze.cellAt(new Position(0, 1)));
    }

    @Test
    void registersBidirectionalLoopholePairs() {
        Position first = new Position(0, 0);
        Position second = new Position(2, 0);

        Maze maze = new MazeBuilder()
                .size(3, 1)
                .cell(first, LOOPHOLE)
                .cell(second, LOOPHOLE)
                .loopholePair(first, second)
                .build();

        assertEquals(second, maze.partnerOf(first));
        assertEquals(first, maze.partnerOf(second));
        assertNull(maze.partnerOf(new Position(1, 0)));
    }

    @Test
    void supportsMultipleIndependentLoopholePairs() {
        Position first = new Position(0, 0);
        Position second = new Position(1, 0);
        Position third = new Position(2, 0);
        Position fourth = new Position(3, 0);

        Maze maze = new MazeBuilder()
                .size(4, 1)
                .loopholePair(first, second)
                .loopholePair(third, fourth)
                .build();

        assertEquals(second, maze.partnerOf(first));
        assertEquals(first, maze.partnerOf(second));
        assertEquals(fourth, maze.partnerOf(third));
        assertEquals(third, maze.partnerOf(fourth));
    }

    @Test
    void acceptsConfigurationInAnyOrder() {
        Maze maze = new MazeBuilder()
                .cell(new Position(0, 0), ENTRANCE)
                .loopholePair(new Position(1, 0), new Position(2, 0))
                .size(3, 1)
                .build();

        assertEquals(3, maze.width());
        assertEquals(1, maze.height());
        assertEquals(ENTRANCE, maze.cellAt(new Position(0, 0)));
        assertEquals(new Position(2, 0), maze.partnerOf(new Position(1, 0)));
    }

    @Test
    void laterCellConfigurationReplacesEarlierOne() {
        Maze maze = new MazeBuilder()
                .size(1, 1)
                .cell(new Position(0, 0), FLOOR)
                .cell(new Position(0, 0), EXIT)
                .build();

        assertEquals(EXIT, maze.cellAt(new Position(0, 0)));
    }

    @Test
    void buildsIndependentMazesWhenReused() {
        MazeBuilder builder = new MazeBuilder()
                .size(1, 1)
                .cell(new Position(0, 0), ENTRANCE);

        Maze first = builder.build();
        Maze second = builder.cell(new Position(0, 0), EXIT).build();

        assertEquals(ENTRANCE, first.cellAt(new Position(0, 0)));
        assertEquals(EXIT, second.cellAt(new Position(0, 0)));
    }

    @Test
    void buildRequiresConfiguredSize() {
        assertThrows(IllegalStateException.class, () -> new MazeBuilder().build());
        assertThrows(IllegalStateException.class,
                () -> new MazeBuilder().cell(new Position(0, 0), FLOOR).build());
    }

    @Test
    void rejectsNonPositiveDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().size(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().size(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().size(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder().size(1, -1));
    }

    @Test
    void rejectsNullCellArguments() {
        MazeBuilder builder = new MazeBuilder().size(1, 1);

        assertThrows(NullPointerException.class, () -> builder.cell(null, FLOOR));
        assertThrows(NullPointerException.class, () -> builder.cell(new Position(0, 0), null));
    }

    @Test
    void rejectsCellsOutsideConfiguredBounds() {
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder()
                .size(2, 2)
                .cell(new Position(2, 0), FLOOR)
                .build());
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder()
                .size(2, 2)
                .cell(new Position(0, -1), FLOOR)
                .build());
    }

    @Test
    void rejectsLoopholesOutsideConfiguredBounds() {
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder()
                .size(2, 2)
                .loopholePair(new Position(0, 0), new Position(2, 0))
                .build());
    }

    @Test
    void rejectsInvalidLoopholePairs() {
        MazeBuilder builder = new MazeBuilder().size(2, 2);
        Position position = new Position(0, 0);

        assertThrows(NullPointerException.class, () -> builder.loopholePair(null, position));
        assertThrows(NullPointerException.class, () -> builder.loopholePair(position, null));
        assertThrows(IllegalArgumentException.class, () -> builder.loopholePair(position, position));
    }
}
