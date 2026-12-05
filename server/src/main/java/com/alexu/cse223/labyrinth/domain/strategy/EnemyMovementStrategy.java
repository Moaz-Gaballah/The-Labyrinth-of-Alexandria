package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

public interface EnemyMovementStrategy {
    String levelId();
    Position nextMove(Enemy enemy, MovementContext context);
}
