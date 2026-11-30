package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.springframework.stereotype.Component;

@Component
public class GreedyChaseStrategy implements EnemyMovementStrategy {
    public GreedyChaseStrategy() {}
    public GreedyChaseStrategy(int radius) {}
    @Override public String levelId() { throw new UnsupportedOperationException(); }
    @Override public Position nextMove(Enemy enemy, MovementContext context) { throw new UnsupportedOperationException(); }
}
