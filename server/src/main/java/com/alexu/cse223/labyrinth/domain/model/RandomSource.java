package com.alexu.cse223.labyrinth.domain.model;

public interface RandomSource {
    int nextInt(int bound);
    double nextDouble();
}
