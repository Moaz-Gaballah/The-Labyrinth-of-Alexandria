package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;

public interface MazeSource {
    Maze load(String mazeId);
}
