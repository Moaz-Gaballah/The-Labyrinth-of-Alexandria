package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;
import java.util.Map;

public class Maze implements MazeView {
    public Maze(Cell[][] grid, Map<Position, Position> loopholes) {}
    public int width() { throw new UnsupportedOperationException(); }
    public int height() { throw new UnsupportedOperationException(); }
    public boolean contains(Position position) { throw new UnsupportedOperationException(); }
    public Cell cellAt(Position position) { throw new UnsupportedOperationException(); }
    public Position partnerOf(Position loophole) { throw new UnsupportedOperationException(); }
    @Override public boolean isEnemyWalkable(Position position) { throw new UnsupportedOperationException(); }
    @Override public List<Position> floorCells() { throw new UnsupportedOperationException(); }
    @Override public Position entrance() { throw new UnsupportedOperationException(); }
    @Override public List<Position> exits() { throw new UnsupportedOperationException(); }
}
