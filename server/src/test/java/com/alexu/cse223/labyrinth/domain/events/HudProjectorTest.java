package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HudProjectorTest {

    private static final double DELTA = 0.0001;

    private final MazeView maze = new MazeView() {
        @Override public boolean isEnemyWalkable(Position position) { return true; }
        @Override public List<Position> floorCells() { return List.of(); }
        @Override public Position entrance() { return new Position(0, 0); }
        @Override public List<Position> exits() { return List.of(new Position(5, 0)); }
    };

    private HudProjector projector() {
        return new HudProjector(maze, new HudState(3, new Position(5, 5), 0, 0, "EASY", 99.0));
    }

    @Test
    void initialBearingIsRecalculated() {
        assertEquals(0.0, projector().state().bearing(), DELTA);
    }

    @Test
    void heroMovedUpdatesPositionTurnAndBearing() {
        HudProjector projector = projector();

        projector.onEvent(new HeroMoved(new Position(5, 5), new Position(0, 0), 1));

        HudState state = projector.state();
        assertEquals(new Position(0, 0), state.position());
        assertEquals(1, state.turn());
        assertEquals(90.0, state.bearing(), DELTA);
    }

    @Test
    void lifeLostUpdatesLivesAndRespawnPosition() {
        HudProjector projector = projector();

        projector.onEvent(new LifeLost(new Position(2, 0), 2));

        HudState state = projector.state();
        assertEquals(2, state.lives());
        assertEquals(new Position(2, 0), state.position());
        assertEquals(90.0, state.bearing(), DELTA);
    }

    @Test
    void gemCollectedUpdatesGemsAndLives() {
        HudProjector projector = projector();

        projector.onEvent(new GemCollected(1, 4));

        assertEquals(1, projector.state().gems());
        assertEquals(4, projector.state().lives());
    }

    @Test
    void teleportUpdatesPositionAndBearing() {
        HudProjector projector = projector();

        projector.onEvent(new TeleportedThroughLoophole(new Position(0, 0), new Position(5, 3)));

        assertEquals(new Position(5, 3), projector.state().position());
        assertEquals(0.0, projector.state().bearing(), DELTA);
    }

    @Test
    void gameEndedDoesNotChangeTheHud() {
        HudProjector projector = projector();
        HudState before = projector.state();

        projector.onEvent(new GameEnded(true, 9));

        assertEquals(before, projector.state());
    }
}