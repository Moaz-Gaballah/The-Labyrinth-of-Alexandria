package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.alexu.cse223.labyrinth.domain.model.Cell.*;
import static org.junit.jupiter.api.Assertions.*;

class TextMazeAdapterTest {

    private static final List<String> VALID_MAZE = List.of(
            "#######",
            "#E....#",
            "#.###.#",
            "#...L.#",
            "#.###.#",
            "#L...X#",
            "#######"
    );

    private static LegacyTextReader readerFor(List<String> lines) {
        return new LegacyTextReader() {
            @Override
            public List<String> readLines(String fileName) {
                return lines;
            }
        };
    }

    @Test
    void adaptsLegacyTextLinesIntoValidMaze() {
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(VALID_MAZE));

        Maze maze = adapter.load("level1");

        assertEquals(7, maze.width());
        assertEquals(7, maze.height());
        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(5, 5)), maze.exits());
        assertEquals(WALL, maze.cellAt(new Position(0, 0)));
        assertEquals(FLOOR, maze.cellAt(new Position(2, 1)));
        assertEquals(EXIT, maze.cellAt(new Position(5, 5)));
        assertDoesNotThrow(() -> new MazeValidator().validate(maze));
    }

    @Test
    void pairsLoopholesInRowMajorOrder() {
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(VALID_MAZE));

        Maze maze = adapter.load("level1");

        assertEquals(LOOPHOLE, maze.cellAt(new Position(4, 3)));
        assertEquals(LOOPHOLE, maze.cellAt(new Position(1, 5)));
        assertEquals(new Position(1, 5), maze.partnerOf(new Position(4, 3)));
        assertEquals(new Position(4, 3), maze.partnerOf(new Position(1, 5)));
    }

    @Test
    void addsTxtExtensionOnlyWhenMissing() {
        List<String> requested = new ArrayList<>();
        LegacyTextReader reader = new LegacyTextReader() {
            @Override
            public List<String> readLines(String fileName) {
                requested.add(fileName);
                return VALID_MAZE;
            }
        };
        TextMazeAdapter adapter = new TextMazeAdapter(reader);

        adapter.load("level1");
        adapter.load("level2.txt");

        assertEquals(List.of("level1.txt", "level2.txt"), requested);
    }

    @Test
    void rejectsMazeWithUnpairedLoophole() {
        List<String> rows = List.of(
                "#####",
                "#E.L#",
                "#...#",
                "#.X.#",
                "#####"
        );
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(rows));

        assertThrows(InvalidMazeException.class, () -> adapter.load("odd"));
    }

    @Test
    void rejectsUnknownSymbol() {
        List<String> rows = List.of(
                "#####",
                "#E?#X",
                "#####"
        );
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(rows));

        assertThrows(InvalidMazeException.class, () -> adapter.load("unknown"));
    }

    @Test
    void rejectsRaggedRows() {
        List<String> rows = List.of(
                "#####",
                "#E..#",
                "####",
                "#####"
        );
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(rows));

        assertThrows(InvalidMazeException.class, () -> adapter.load("ragged"));
    }

    @Test
    void rejectsMazeThatFailsValidation() {
        List<String> rows = List.of(
                "#####",
                "#E..#",
                "#####"
        );
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(rows));

        assertThrows(InvalidMazeException.class, () -> adapter.load("no-exit"));
    }

    @Test
    void mapsWellSymbols() {
        List<String> rows = List.of(
                "#######",
                "#E.W..#",
                "#.###.#",
                "#...#.#",
                "#.#.#.#",
                "#...#X#",
                "#######"
        );
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(rows));

        Maze maze = adapter.load("wells");

        assertEquals(WELL, maze.cellAt(new Position(3, 1)));
    }

    @Test
    void rejectsNullReaderAndBlankId() {
        assertThrows(NullPointerException.class, () -> new TextMazeAdapter(null));
        TextMazeAdapter adapter = new TextMazeAdapter(readerFor(VALID_MAZE));
        assertThrows(InvalidMazeException.class, () -> adapter.load("  "));
    }
}
