package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public class GameState {
    public GameState(Maze maze, Hero hero, List<MovableEnemy> enemies, Instant startedAt) {}
    public Maze maze() { throw new UnsupportedOperationException(); }
    public Hero hero() { throw new UnsupportedOperationException(); }
    public List<MovableEnemy> enemies() { throw new UnsupportedOperationException(); }
    public Set<Gem> gems() { throw new UnsupportedOperationException(); }
    public int turn() { throw new UnsupportedOperationException(); }
    public GameStatus status() { throw new UnsupportedOperationException(); }
    public Duration elapsed(Instant now) { throw new UnsupportedOperationException(); }
    public void nextTurn() { throw new UnsupportedOperationException(); }
    public void addGem(Gem gem) { throw new UnsupportedOperationException(); }
    public boolean removeGemAt(Position position) { throw new UnsupportedOperationException(); }
    public void finish(GameStatus result) { throw new UnsupportedOperationException(); }
}
