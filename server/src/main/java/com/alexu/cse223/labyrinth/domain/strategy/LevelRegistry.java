package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LevelRegistry {
    public LevelRegistry(List<EnemyMovementStrategy> strategies) {}
    public EnemyMovementStrategy get(String levelId) { throw new UnsupportedOperationException(); }
    public List<String> ids() { throw new UnsupportedOperationException(); }
}
