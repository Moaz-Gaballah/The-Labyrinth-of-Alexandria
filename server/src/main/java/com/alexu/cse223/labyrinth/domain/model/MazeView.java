package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;

public interface MazeView {
    boolean isEnemyWalkable(Position position);
    List<Position> floorCells();
    Position entrance();
    List<Position> exits();
}
