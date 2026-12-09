package com.alexu.cse223.labyrinth.domain.adapter;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link HudAdapterImpl}.
 */
class HudAdapterTest {

    @Test
    @Disabled("TODO: implement unit test")
    void toHudDto_mapsAllFieldsAndMaxLives() {
        // TODO: construct HudState + GameState, call toHudDto, assert all HudDto fields including Hero.MAX_LIVES
    }

    @Test
    @Disabled("TODO: implement unit test")
    void toGameStateDto_mapsGridEnemiesGemsAndUniqueLoopholePairs() {
        // TODO: construct Maze with loopholes + GameState, call toGameStateDto, assert grid[y][x] and deduplicated loopholePairs
    }

    @Test
    @Disabled("TODO: implement unit test")
    void toHudDto_nullInputs_throwsNullPointerException() {
        // TODO: assert NullPointerException when hudState or gameState is null
    }

    @Test
    @Disabled("TODO: implement unit test")
    void toGameStateDto_invalidInputs_throwsExpectedException() {
        // TODO: assert IllegalArgumentException for blank gameId/levelId and NullPointerException for null state
    }
}
