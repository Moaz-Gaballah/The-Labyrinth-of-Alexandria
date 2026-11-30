package com.alexu.cse223.labyrinth.domain.model;

public class Guardian implements MovableEnemy {
    public Guardian(Position start) {}
    @Override public Position position() { throw new UnsupportedOperationException(); }
    @Override public void moveTo(Position target) { throw new UnsupportedOperationException(); }
}
