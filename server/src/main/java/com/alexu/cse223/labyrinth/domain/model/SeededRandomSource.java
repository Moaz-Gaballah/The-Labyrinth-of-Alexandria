package com.alexu.cse223.labyrinth.domain.model;

public class SeededRandomSource implements RandomSource {
    public SeededRandomSource(long seed) {}
    @Override public int nextInt(int bound) { throw new UnsupportedOperationException(); }
    @Override public double nextDouble() { throw new UnsupportedOperationException(); }
}
