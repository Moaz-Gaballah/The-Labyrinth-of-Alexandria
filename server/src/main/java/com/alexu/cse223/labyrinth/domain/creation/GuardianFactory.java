package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.MovableEnemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

public class GuardianFactory implements EnemyFactory {
    @Override public MovableEnemy create(Position start) { throw new UnsupportedOperationException(); }
}
