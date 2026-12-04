package com.alexu.cse223.labyrinth.domain.events;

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
}