package com.alexu.cse223.labyrinth.domain.strategy;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry mapping level identifiers to their {@link EnemyMovementStrategy} implementations.
 *
 * <p>Preserves registration order when listing available level identifiers.
 */
@Component
public class LevelRegistry {

    private final Map<String, EnemyMovementStrategy> levels = new LinkedHashMap<>();

    /**
     * Creates a registry populated with the given strategies.
     *
     * @param strategies the strategies to register; must not be {@code null}
     * @throws IllegalStateException if two strategies share the same level identifier
     * @throws NullPointerException if {@code strategies} or any element in it is {@code null}
     */
    public LevelRegistry(List<EnemyMovementStrategy> strategies) {
        for (EnemyMovementStrategy strategy : strategies) {
            EnemyMovementStrategy previous = levels.put(strategy.levelId(), strategy);
            if (previous != null) {
                throw new IllegalStateException("Duplicate level id: " + strategy.levelId());
            }
        }
    }

    /**
     * Returns the movement strategy registered for the given level identifier.
     *
     * @param levelId the level identifier to look up
     * @return the matching strategy, never {@code null}
     * @throws IllegalArgumentException if no strategy is registered for {@code levelId}
     */
    public EnemyMovementStrategy get(String levelId) {
        EnemyMovementStrategy strategy = levels.get(levelId);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown level: " + levelId);
        }
        return strategy;
    }

    /**
     * Returns an unmodifiable list of all registered level identifiers in registration order.
     *
     * @return an unmodifiable list of level identifiers, never {@code null}
     */
    public List<String> ids() {
        return List.copyOf(levels.keySet());
    }
}