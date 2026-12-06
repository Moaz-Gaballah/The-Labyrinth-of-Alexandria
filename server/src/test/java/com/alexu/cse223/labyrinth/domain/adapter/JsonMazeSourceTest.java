package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class JsonMazeSourceTest {

    @TempDir
    Path tempDirectory;

    @Test
    void loadsShippedMazeFiles() {
        JsonMazeSource source = new JsonMazeSource();
        MazeValidator validator = new MazeValidator();

        Maze first = source.load("maze1");
        Maze second = source.load("maze2");

        assertEquals(15, first.width());
        assertEquals(11, first.height());
        assertEquals(new Position(1, 1), first.entrance());
        assertFalse(first.exits().isEmpty());

        assertEquals(19, second.width());
        assertEquals(13, second.height());
        assertEquals(new Position(1, 1), second.entrance());
        assertFalse(second.exits().isEmpty());

        assertDoesNotThrow(() -> validator.validate(first));
        assertDoesNotThrow(() -> validator.validate(second));
        assertTrue(first.partnerOf(new Position(6, 7)) != null);
        assertTrue(second.partnerOf(new Position(1, 8)) != null);
    }

    @Test
    void loadsMazeWithExplicitLoopholesFromDirectory() throws IOException {
        writeMaze("custom.json", """
                {
                  "width": 5,
                  "height": 3,
                  "grid": [
                    ["E", ".", ".", "L", "#"],
                    ["#", "#", "#", "#", "#"],
                    ["X", ".", ".", "L", "#"]
                  ],
                  "loopholes": [
                    { "from": [3, 0], "to": { "x": 3, "y": 2 } }
                  ]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        Maze maze = source.load("custom");

        assertEquals(5, maze.width());
        assertEquals(3, maze.height());
        assertEquals(ENTRANCE, maze.cellAt(new Position(0, 0)));
        assertEquals(EXIT, maze.cellAt(new Position(0, 2)));
        assertEquals(new Position(3, 2), maze.partnerOf(new Position(3, 0)));
        assertDoesNotThrow(() -> new MazeValidator().validate(maze));
    }

    @Test
    void loadsMazeFromTextRows() throws IOException {
        writeMaze("text-rows.json", """
                {
                  "layout": [
                    "E.X"
                  ]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        Maze maze = source.load("text-rows.json");

        assertEquals(3, maze.width());
        assertEquals(new Position(0, 0), maze.entrance());
        assertEquals(EXIT, maze.cellAt(new Position(2, 0)));
    }

    @Test
    void loadsMazeFromArrayOfCellNames() throws IOException {
        writeMaze("names.json", """
                {
                  "cells": [
                    ["WALL", "WALL", "WALL"],
                    ["ENTRANCE", "FLOOR", "EXIT"],
                    ["WALL", "WALL", "WALL"]
                  ]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        Maze maze = source.load("names");

        assertEquals(3, maze.width());
        assertEquals(3, maze.height());
        assertEquals(ENTRANCE, maze.cellAt(new Position(0, 1)));
        assertEquals(FLOOR, maze.cellAt(new Position(1, 1)));
        assertEquals(EXIT, maze.cellAt(new Position(2, 1)));
        assertDoesNotThrow(() -> new MazeValidator().validate(maze));
    }

    @Test
    void loadsMazeFromNewlineString() throws IOException {
        writeMaze("newline.json", """
                {
                  "rows": "#####\\n#E.X#\\n#####"
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        Maze maze = source.load("newline");

        assertEquals(5, maze.width());
        assertEquals(3, maze.height());
        assertEquals(EXIT, maze.cellAt(new Position(3, 1)));
    }

    @Test
    void loadsLoopholesSuppliedAsFourCoordinates() throws IOException {
        writeMaze("coordinates.json", """
                {
                  "rows": ["E.L#", "####", "X.L#"],
                  "portals": [[2, 0, 2, 2]]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        Maze maze = source.load("coordinates");

        assertEquals(new Position(2, 2), maze.partnerOf(new Position(2, 0)));
        assertDoesNotThrow(() -> new MazeValidator().validate(maze));
    }

    @Test
    void rejectsLoopholeUsedInTwoPairs() throws IOException {
        writeMaze("duplicate-loophole.json", """
                {
                  "rows": ["E.L#", "####", "X.L#"],
                  "loopholes": [[2, 0, 2, 2], [2, 0, 2, 2]]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        assertThrows(InvalidMazeException.class, () -> source.load("duplicate-loophole"));
    }

    @Test
    void throwsWhenMazeDoesNotExist() {
        JsonMazeSource source = new JsonMazeSource();

        assertThrows(InvalidMazeException.class, () -> source.load("missing-maze"));
    }

    @Test
    void throwsWhenMazeIdIsBlank() {
        JsonMazeSource source = new JsonMazeSource();

        assertThrows(InvalidMazeException.class, () -> source.load(""));
    }

    @Test
    void rejectsMalformedJson() throws IOException {
        writeMaze("broken.json", "{ this is not json ");
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        assertThrows(InvalidMazeException.class, () -> source.load("broken"));
    }

    @Test
    void rejectsMazeThatFailsValidation() throws IOException {
        writeMaze("no-exit.json", """
                {
                  "rows": [
                    "#####",
                    "#E..#",
                    "#####"
                  ]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        assertThrows(InvalidMazeException.class, () -> source.load("no-exit"));
    }

    @Test
    void rejectsDeclaredSizeMismatch() throws IOException {
        writeMaze("wrong-size.json", """
                {
                  "width": 10,
                  "rows": [
                    "#####",
                    "#E.X#",
                    "#####"
                  ]
                }
                """);
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        assertThrows(InvalidMazeException.class, () -> source.load("wrong-size"));
    }

    @Test
    void rejectsMazeWithoutRows() throws IOException {
        writeMaze("empty.json", "{ \"name\": \"empty\" }");
        JsonMazeSource source = new JsonMazeSource(this.tempDirectory);

        assertThrows(InvalidMazeException.class, () -> source.load("empty"));
    }

    private void writeMaze(String fileName, String contents) throws IOException {
        Files.writeString(this.tempDirectory.resolve(fileName), contents);
    }
}
