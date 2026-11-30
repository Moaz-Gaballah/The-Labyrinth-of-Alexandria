package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;

public class GameEngine {
    public GameEngine(EnemyMovementStrategy strategy, RandomSource random,
                      GemSpawner spawner, EventBus bus) {}
    public void move(GameState state, Direction direction) { throw new UnsupportedOperationException(); }
    private void applyCellEffects(GameState state) { throw new UnsupportedOperationException(); }
    private void moveEnemies(GameState state) { throw new UnsupportedOperationException(); }
    private boolean isCaught(GameState state) { throw new UnsupportedOperationException(); }
    private void loseLife(GameState state) { throw new UnsupportedOperationException(); }
    private void finish(GameState state, GameStatus result) { throw new UnsupportedOperationException(); }
}
