package com.alexu.cse223.labyrinth.domain.model;

/**
 * Metadata describing an available maze template.
 *
 * @param id unique maze identifier
 * @param name display name of the maze
 * @param width grid width in cells
 * @param height grid height in cells
 * @param cells optional 2D cell grid for minimap preview
 */
public record MazeInfo(String id, String name, int width, int height, Cell[][] cells) {

    /**
     * Convenience constructor omitting cell layout.
     *
     * @param id unique maze identifier
     * @param name display name of the maze
     * @param width grid width in cells
     * @param height grid height in cells
     */
    public MazeInfo(String id, String name, int width, int height) {
        this(id, name, width, height, null);
    }
}
