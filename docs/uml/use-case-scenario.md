# Use-Case Specification: Play One Turn

- **Use Case:** Play One Turn
- **Primary Actor:** Player
- **Preconditions:**
  1. A game session exists in `GameRegistry` with status `IN_PROGRESS`.
  2. The player is viewing the active maze board (`/game`) and HUD in the Angular client.
- **Postconditions:**
  - Either the game advances by 1 turn with updated hero/enemy/gem positions and HUD projection, or the game transitions to `WON` or `LOST`.

## Main Success Scenario (Normal Flow)

1. The player presses a movement key (`Arrow` or `W/A/S/D`) in `MAZEBOARD`.
2. `GameService` sends `POST /api/games/{id}/moves` with `{ direction }` to `GameController`.
3. `GameController` delegates to `GameFacade.move(gameId, direction)`, which loads the `GameState` and `SessionConfig` and invokes `GameEngine.move(state, direction)`.
4. `GameEngine` verifies the game is `IN_PROGRESS` and the target cell is within bounds and not a `WALL`.
5. `GameEngine` moves the hero one cell, increments the turn counter, and publishes `HeroMoved` to `EventBus`.
6. `GameEngine` applies the target cell's effect (standard `FLOOR` or `ENTRANCE`: no special effect).
7. `GameEngine` checks for enemy collision (none).
8. `GameEngine` moves every `MovableEnemy` one cell according to the session's `EnemyMovementStrategy` (`RandomWalkStrategy`, `GreedyChaseStrategy`, or `ShortestPathChaseStrategy`), forbidding `WALL`, `WELL`, `LOOPHOLE`, and enemy stacking.
9. `GameEngine` re-checks enemy collision (none).
10. `GemSpawner` attempts to spawn a gem on a free `FLOOR` cell (`p = 0.15`, max `G = 3` gems on board).
11. `GameController` drains the turn's `DomainEventDto` list from `EventLog`, converts the state via `HudAdapter`, and returns `MoveResponse` (`200 OK`).
12. `GameService` updates its signals, emits the events to `HUD`, and refreshes `GET /api/games/{id}/hud`.

## Alternative & Exception Flows

- **A1 — Illegal Move (Wall or Out of Bounds):** At step 4, if the target cell is a `WALL` or outside `[0..W-1, 0..H-1]`, `GameEngine` throws `IllegalMoveException`. `GlobalExceptionHandler` returns `400 Bad Request` (`ApiErrorResponse`), and the turn is **not** consumed.
- **A2 — Game Already Ended:** At step 4, if `state.status() != IN_PROGRESS`, `GameEngine` throws `GameOverException`, mapped to `409 Conflict`.
- **A3 — Unknown Session ID:** At step 3, if `gameId` is not found in `GameRegistry`, `GameFacadeImpl` throws `NoSuchElementException`, mapped to `404 Not Found`.
- **A4 — Hero Steps on `EXIT`:** At step 6, `GameState` transitions to `WON`, `GameEnded(true, turn)` is published, and enemy movement/spawning are skipped.
- **A5 — Hero Steps on `GEM`:** At step 6, the gem is removed, `gemsCollected` increments, hero lives increment (capped at `5`), and `GemCollected` is published.
- **A6 — Hero Steps on `LOOPHOLE`:** At step 6, the hero is instantly teleported to the paired loophole without losing a life and without re-triggering the partner, and `TeleportedThroughLoophole` is published.
- **A7 — Hero Steps on `WELL` or Collides with Enemy:** At step 6, 7, or 9, the hero loses 1 life, is returned to `ENTRANCE`, and `LifeLost` is published. If `lives == 0`, `GameState` transitions to `LOST` and `GameEnded(false, turn)` is published.
