package com.alexu.cse223.labyrinth.domain.events;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventLogTest {

    @Test
    void drainReturnsEventsInOrder() {
        EventLog log = new EventLog();
        GameEvent first = new GameEvent() {};
        GameEvent second = new GameEvent() {};

        log.onEvent(first);
        log.onEvent(second);

        assertEquals(List.of(first, second), log.drain());
    }

    @Test
    void drainClearsTheLog() {
        EventLog log = new EventLog();
        log.onEvent(new GameEvent() {});

        log.drain();

        assertTrue(log.drain().isEmpty());
    }
}