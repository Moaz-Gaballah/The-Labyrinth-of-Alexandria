package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;

public class TextMazeAdapter implements MazeSource {
    public TextMazeAdapter(LegacyTextReader reader) {}
    @Override public Maze load(String mazeId) { throw new UnsupportedOperationException(); }
}
