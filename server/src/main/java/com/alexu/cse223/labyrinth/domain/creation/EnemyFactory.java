package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

public interface EnemyFactory {
    MovableEnemy create(Position start);
}
