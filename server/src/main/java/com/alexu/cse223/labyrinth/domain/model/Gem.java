package com.alexu.cse223.labyrinth.domain.model;

/**
 * Represents a collectible gem at a specific maze position.
 *
 * <p>Equality, hash code, and string representation are value-based on the position, so a gem
 * can be found or removed by creating a new instance with the same position.
 *
 * @param position the gem's grid position; may be {@code null} because the record performs no
 *     validation
 * @see GameState#addGem(Gem)
 * @see GameState#removeGemAt(Position)
 */
public record Gem(Position position) {}
