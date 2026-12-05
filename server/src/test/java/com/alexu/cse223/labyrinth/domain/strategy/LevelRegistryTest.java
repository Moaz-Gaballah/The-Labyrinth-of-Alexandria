package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LevelRegistryTest {

    private final RandomWalkStrategy easy = new RandomWalkStrategy();
    private final GreedyChaseStrategy medium = new GreedyChaseStrategy();
    private final ShortestPathChaseStrategy hard = new ShortestPathChaseStrategy();

    private LevelRegistry registry() {
        return new LevelRegistry(List.of(easy, medium, hard));
    }

    @Test
    void findsEachStrategyByItsLevelId() {
        LevelRegistry registry = registry();

        assertSame(easy, registry.get("EASY"));
        assertSame(medium, registry.get("MEDIUM"));
        assertSame(hard, registry.get("HARD"));
    }

    @Test
    void listsLevelIdsInRegistrationOrder() {
        assertEquals(List.of("EASY", "MEDIUM", "HARD"), registry().ids());
    }

    @Test
    void rejectsAnUnknownLevel() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> registry().get("NIGHTMARE"));

        assertEquals("Unknown level: NIGHTMARE", error.getMessage());
    }

    @Test
    void rejectsTwoStrategiesWithTheSameLevelId() {
        assertThrows(IllegalStateException.class,
                () -> new LevelRegistry(List.of(new RandomWalkStrategy(), new RandomWalkStrategy())));
    }

    @Test
    void aFourthLevelNeedsOnlyANewClass() {
        EnemyMovementStrategy nightmare = new EnemyMovementStrategy() {
            @Override public String levelId() { return "NIGHTMARE"; }
            @Override public Position nextMove(Enemy enemy, MovementContext context) {
                return enemy.position();
            }
        };

        LevelRegistry registry = new LevelRegistry(List.of(easy, medium, hard, nightmare));

        assertSame(nightmare, registry.get("NIGHTMARE"));
        assertEquals(List.of("EASY", "MEDIUM", "HARD", "NIGHTMARE"), registry.ids());
    }
}