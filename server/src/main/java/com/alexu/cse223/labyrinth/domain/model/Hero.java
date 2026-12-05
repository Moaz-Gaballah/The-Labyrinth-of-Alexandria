package com.alexu.cse223.labyrinth.domain.model;

public class Hero {
    public Hero(Position start) {}
    public Position position() { throw new UnsupportedOperationException(); }
    public int lives() { throw new UnsupportedOperationException(); }
    public int gemsCollected() { throw new UnsupportedOperationException(); }
    public void moveTo(Position target) { throw new UnsupportedOperationException(); }
    public void loseLife() { throw new UnsupportedOperationException(); }
    public void collectGem() { throw new UnsupportedOperationException(); }
}
