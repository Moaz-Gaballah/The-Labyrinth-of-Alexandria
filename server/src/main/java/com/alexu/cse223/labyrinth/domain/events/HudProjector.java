package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.MazeView;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * A {@link GameEventListener} that maintains a projected {@link HudState} from gameplay events.
 *
 * <p>This class is not thread-safe.
 */
public class HudProjector implements GameEventListener {

    private final MazeView maze;
    private HudState state;

    /**
     * Creates a projector initialized with the given maze and starting HUD state.
     *
     * <p>The initial bearing is computed immediately from {@code initial.position()} toward the
     * nearest exit in {@code maze}.
     *
     * @param maze the maze view providing exit positions; must not be {@code null}
     * @param initial the initial HUD state; must not be {@code null}
     * @throws IllegalArgumentException if {@code maze.exits()} is empty
     * @throws NullPointerException if {@code maze} or {@code initial} is {@code null}
     */
    public HudProjector(MazeView maze, HudState initial) {
        this.maze = maze;
        this.state = initial;
        this.state = build(initial.lives(), initial.position(), initial.turn(), initial.gems());
    }

    /**
     * Updates the projected HUD state in response to movement, life loss, gem collection, or
     * teleportation events.
     *
     * <p>Unrecognized events and {@code null} are ignored. Any state change recomputes the compass
     * bearing toward the nearest exit.
     *
     * @param event the gameplay event to apply
     */
    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof HeroMoved e) {
            state = build(state.lives(), e.to(), e.turn(), state.gems());
        } else if (event instanceof LifeLost e) {
            state = build(e.livesLeft(), e.respawn(), state.turn(), state.gems());
        } else if (event instanceof GemCollected e) {
            state = build(e.livesLeft(), state.position(), state.turn(), e.gems());
        } else if (event instanceof TeleportedThroughLoophole e) {
            state = build(state.lives(), e.to(), state.turn(), state.gems());
        }
    }

    /**
     * Returns the current projected HUD state.
     *
     * @return the current HUD state, never {@code null}
     */
    public HudState state() {
        return state;
    }

    private HudState build(int lives, Position position, int turn, int gems) {
        Position exit = Compass.nearestExit(position, maze.exits());
        double bearing = Compass.bearing(position, exit);
        return new HudState(lives, position, turn, gems, state.levelId(), bearing);
    }
}