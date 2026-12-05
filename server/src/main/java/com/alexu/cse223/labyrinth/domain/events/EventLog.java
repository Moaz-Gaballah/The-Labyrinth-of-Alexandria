package com.alexu.cse223.labyrinth.domain.events;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link GameEventListener} that buffers received events until they are drained.
 *
 * <p>This class is not thread-safe.
 */
public class EventLog implements GameEventListener {

    private final List<GameEvent> events = new ArrayList<>();

    /**
     * Appends the received event to the internal log.
     *
     * @param event the event to record
     */
    @Override
    public void onEvent(GameEvent event) {
        events.add(event);
    }

    /**
     * Returns all buffered events in arrival order and clears the log.
     *
     * @return a new list of recorded events, never {@code null}
     */
    public List<GameEvent> drain() {
        List<GameEvent> copy = new ArrayList<>(events);
        events.clear();
        return copy;
    }
}