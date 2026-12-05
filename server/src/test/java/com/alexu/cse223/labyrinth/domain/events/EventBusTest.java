package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventBusTest {

    @Test
    void deliversPublishedEventToSubscriber() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEvent event = new GameEvent() {};

        bus.subscribe(received::add);
        bus.publish(event);

        assertEquals(List.of(event), received);
    }

    @Test
    void deliversEveryEventType() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(received::add);

        List<GameEvent> events = List.of(
                new HeroMoved(new Position(0, 0), new Position(1, 0), 1),
                new LifeLost(new Position(0, 0), 2),
                new GemCollected(1, 4),
                new TeleportedThroughLoophole(new Position(1, 1), new Position(4, 4)),
                new GameEnded(true, 10));

        events.forEach(bus::publish);

        assertEquals(events, received);
    }
}