package com.alexu.cse223.labyrinth.domain.model;

/**
 * Metadata describing an available maze template.
 *
 * @param mazeId unique maze identifier
 * @param name display name of the maze
 * @param width grid width in cells
 * @param height grid height in cells
 */
public record MazeInfo(String mazeId, String name, int width, int height) {
}
