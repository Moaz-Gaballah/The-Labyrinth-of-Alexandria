package com.alexu.cse223.labyrinth.domain.events;

/**
 * Listener that receives domain events published during gameplay.
 */
public interface GameEventListener {

    /**
     * Handles a published game event.
     *
     * @param event the published game event
     */
    void onEvent(GameEvent event);
}
