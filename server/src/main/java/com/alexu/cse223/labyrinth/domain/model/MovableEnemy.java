package com.alexu.cse223.labyrinth.domain.model;

public interface MovableEnemy extends Enemy {
    void moveTo(Position target);
}
