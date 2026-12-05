package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class MazeTest {

    private static Cell[][] sampleGrid() {
        return new Cell[][]{
                {WALL, WALL, WALL, WALL},
                {WALL, ENTRANCE, FLOOR, WALL},
                {WALL, FLOOR, EXIT, WALL},
                {WALL, WALL, WALL, WALL}
        };
    }

    @Test
    void returnsWidthHeightAndContainsBounds() {
        Maze maze = new Maze(sampleGrid(), Map.of());

        assertEquals(4, maze.width());
        assertEquals(4, maze.height());
        assertTrue(maze.contains(new Position(0, 0)));
        assertTrue(maze.contains(new Position(3, 3)));
        assertFalse(maze.contains(new Position(-1, 0)));
        assertFalse(maze.contains(new Position(4, 0)));
        assertFalse(maze.contains(new Position(0, 4)));
        assertFalse(maze.contains(null));
    }

    @Test
    void returnsEntranceExitsAndFloorCells() {
        Maze maze = new Maze(sampleGrid(), Map.of());

        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(2, 2)), maze.exits());
        assertEquals(List.of(new Position(2, 1), new Position(1, 2)), maze.floorCells());
    }

    @Test
    void isEnemyWalkableRespectsWallsAndBounds() {
        Maze maze = new Maze(sampleGrid(), Map.of());

        assertTrue(maze.isEnemyWalkable(new Position(1, 1))); // entrance
        assertTrue(maze.isEnemyWalkable(new Position(2, 1))); // floor
        assertTrue(maze.isEnemyWalkable(new Position(2, 2))); // exit
        assertFalse(maze.isEnemyWalkable(new Position(0, 0))); // wall
        assertFalse(maze.isEnemyWalkable(new Position(-1, 0)));
        assertFalse(maze.isEnemyWalkable(new Position(4, 0)));
        assertFalse(maze.isEnemyWalkable(null));
    }

    @Test
    void partnerOfReturnsPairedLoopholePosition() {
        Cell[][] grid = {
                {LOOPHOLE, FLOOR, LOOPHOLE}
        };
        Position left = new Position(0, 0);
        Position right = new Position(2, 0);
        Maze maze = new Maze(grid, Map.of(left, right, right, left));

        assertEquals(right, maze.partnerOf(left));
        assertEquals(left, maze.partnerOf(right));
        assertNull(maze.partnerOf(new Position(1, 0)));
        assertThrows(NullPointerException.class, () -> maze.partnerOf(null));
    }

    @Test
    void cellAtReturnsCellAndRejectsOutOfBounds() {
        Maze maze = new Maze(sampleGrid(), Map.of());

        assertEquals(ENTRANCE, maze.cellAt(new Position(1, 1)));
        assertEquals(EXIT, maze.cellAt(new Position(2, 2)));
        assertThrows(IllegalArgumentException.class, () -> maze.cellAt(new Position(-1, 0)));
        assertThrows(IllegalArgumentException.class, () -> maze.cellAt(null));
    }

    @Test
    void entranceThrowsWhenMazeHasNoEntrance() {
        Maze maze = new Maze(new Cell[][]{{FLOOR, WALL}}, Map.of());

        assertThrows(IllegalStateException.class, maze::entrance);
    }

    @Test
    void copiesGridDefensively() {
        Cell[][] grid = sampleGrid();
        Maze maze = new Maze(grid, Map.of());

        grid[1][2] = WALL;

        assertEquals(FLOOR, maze.cellAt(new Position(2, 1)));
    }

    @Test
    void returnedCollectionsAreUnmodifiable() {
        Maze maze = new Maze(sampleGrid(), Map.of());

        assertThrows(UnsupportedOperationException.class,
                () -> maze.exits().add(new Position(0, 0)));
        assertThrows(UnsupportedOperationException.class,
                () -> maze.floorCells().add(new Position(0, 0)));
    }

    @Test
    void rejectsInvalidGrids() {
        assertThrows(NullPointerException.class, () -> new Maze(null, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new Cell[0][], Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new Cell[][]{{}}, Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Maze(new Cell[][]{{WALL, WALL}, {WALL}}, Map.of()));
        assertThrows(NullPointerException.class,
                () -> new Maze(new Cell[][]{{null}}, Map.of()));
    }
}
