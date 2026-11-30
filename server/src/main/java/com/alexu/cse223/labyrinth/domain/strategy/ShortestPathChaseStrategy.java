package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.springframework.stereotype.Component;

@Component
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {
    @Override public String levelId() { throw new UnsupportedOperationException(); }
    @Override public Position nextMove(Enemy enemy, MovementContext context) { throw new UnsupportedOperationException(); }
}
