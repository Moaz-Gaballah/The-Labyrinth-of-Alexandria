package com.alexu.cse223.labyrinth.domain.events;

import java.util.ArrayList;
import java.util.List;

public class EventLog implements GameEventListener {

    private final List<GameEvent> events = new ArrayList<>();

    @Override
    public void onEvent(GameEvent event) {
        events.add(event);
    }

    public List<GameEvent> drain() {
        List<GameEvent> copy = new ArrayList<>(events);
        events.clear();
        return copy;
    }
}