package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.MazeView;

public class HudProjector implements GameEventListener {
    public HudProjector(MazeView maze, HudState initial) {}
    @Override public void onEvent(GameEvent event) { throw new UnsupportedOperationException(); }
    public HudState state() { throw new UnsupportedOperationException(); }
}
