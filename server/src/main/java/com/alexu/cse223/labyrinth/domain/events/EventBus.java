package com.alexu.cse223.labyrinth.domain.events;

import java.util.ArrayList;
import java.util.List;

/**
 * A synchronous event bus that dispatches {@link GameEvent} instances to subscribed listeners.
 *
 * <p>This class is not thread-safe.
 */
public class EventBus {

    private final List<GameEventListener> listeners = new ArrayList<>();

    /**
     * Registers a listener to receive subsequently published events.
     *
     * @param listener the listener to register
     */
    public void subscribe(GameEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Dispatches an event synchronously to all registered listeners in subscription order.
     *
     * @param event the event to dispatch
     */
    public void publish(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
