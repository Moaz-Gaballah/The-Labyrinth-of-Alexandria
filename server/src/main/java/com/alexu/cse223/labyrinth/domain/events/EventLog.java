package com.alexu.cse223.labyrinth.domain.events;

import java.util.List;

public class EventLog implements GameEventListener {
    @Override public void onEvent(GameEvent event) { throw new UnsupportedOperationException(); }
    public List<GameEvent> drain() { throw new UnsupportedOperationException(); }
}
