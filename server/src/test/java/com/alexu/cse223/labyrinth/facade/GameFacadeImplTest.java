package com.alexu.cse223.labyrinth.facade;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameFacadeImplTest {

    @Test
    @Disabled("TODO: implement unit test")
    void startGameDelegatesAndSavesSession() {
        // TODO: mock collaborators, call startGame, verify repository save and returned gameId
    }

    @Test
    @Disabled("TODO: implement unit test")
    void moveDelegatesToEngineAndSavesState() {
        // TODO: mock repository & engine, call move, verify engine.move and repository.save
    }

    @Test
    @Disabled("TODO: implement unit test")
    void getGameThrowsWhenMissing() {
        // TODO: stub empty repository lookup and assert NoSuchElementException
    }

    @Test
    @Disabled("TODO: implement unit test")
    void getHudReturnsProjectedHudForExistingGame() {
        // TODO: stub repository & hudProjector and assert returned HudState
    }

    @Test
    @Disabled("TODO: implement unit test")
    void deleteGameRemovesExistingSession() {
        // TODO: stub existsById=true, call deleteGame, verify deleteById
    }

    @Test
    @Disabled("TODO: implement unit test")
    void listMazesDelegatesToRegistry() {
        // TODO: stub gameRegistry.listMazes() and assert returned list
    }
}
