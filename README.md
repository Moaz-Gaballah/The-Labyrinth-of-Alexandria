# The Labyrinth of Alexandria

**The Labyrinth of Alexandria** is a turn-based maze-escape game built with a **Spring Boot (Java 17)** domain-driven backend and an **Angular 22** single-page frontend. Players enter the catacombs of Kom El-Shoqafa, evade patrolling guardians and wells, teleport through paired loopholes, collect gems for extra lives, and navigate toward the exit using a live event-driven compass HUD.

- **Presentation Video:** [`Video Link`](https://drive.google.com/file/d/1Y5ZIC8KG5ZHisjrBuXOaUWmMOm2vtN4P/view?usp=sharing) 
- **Project Report:** [`docs/report.pdf`](docs/report.pdf)
- **Backend Documentation:** [`server/README.md`](server/README.md)
- **Frontend Documentation:** [`client/README.md`](client/README.md)

---

## Quick Start (Build & Run in ≤ 3 Commands)

### Option A — Using the `Makefile` (recommended)

**Prerequisites:** Java 17+, Maven, Node.js LTS (v20+), and npm.

```bash
make install   # 1. Install client npm packages & cache server Maven dependencies
make dev       # 2. Start Spring Boot (:8080) and Angular (:4200) concurrently
```

### Option B — Manual Two-Terminal Run

```bash
# Terminal 1: Start the Spring Boot backend (http://localhost:8080)
cd server && mvn spring-boot:run

# Terminal 2: Install & start the Angular client (http://localhost:4200)
cd client && npm ci && npm start
```

Open **`http://localhost:4200`** in your browser to play, or **`http://localhost:8080/swagger-ui.html`** to inspect the interactive OpenAPI / Swagger UI.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Backend** | Java 17, Spring Boot 3.4.1 (`spring-boot-starter-web`, `validation`), Springdoc OpenAPI (`2.8.14`), Maven, JaCoCo (`0.8.12`, 80% line coverage threshold) |
| **Frontend** | Angular 22.3 (Standalone Components, Signals, `computed`, `effect`), RxJS 7.8, Tailwind CSS 4, TypeScript 6.0, Vitest |

---

## Project Structure

```text
The-Labyrinth-of-Alexandria/
├── Makefile                               # Unified install, dev, build, and clean targets
├── docs/
│   └── report.pdf                         # Architecture, design patterns, coverage & contribution report
├── server/                                # Spring Boot backend (see server/README.md)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/alexu/cse223/labyrinth/
│       │   ├── api/                       # GameController, GlobalExceptionHandler, DTOs
│       │   ├── facade/                    # GameFacade & GameFacadeImpl
│       │   ├── config/                    # LabyrinthConfig (Spring bean wiring, CORS, maze init)
│       │   └── domain/                    # Pure Java domain (no org.springframework.web imports)
│       │       ├── adapter/               # JsonMazeSource, TextMazeAdapter, MazeValidator, HudAdapter
│       │       ├── creation/              # MazeBuilder, EnemyFactory, GuardianFactory
│       │       ├── engine/                # GameEngine, GemSpawner, domain exceptions
│       │       ├── events/                # EventBus, HudProjector, EventLog, Compass, DomainEvents
│       │       ├── model/                 # Maze, Hero, Guardian, Gem, Cell, GameState, RandomSource
│       │       ├── repository/            # GameRegistry (Singleton), GameRepository, SessionConfig
│       │       └── strategy/              # LevelRegistry, EnemyMovementStrategy (Random, Greedy, BFS)
│       ├── main/resources/mazes/          # 30 shipped JSON mazes (easy/medium/hard 1..10) + maze1.json
│       └── test/                          # JUnit 5 + Mockito + MockMvc test suite
└── client/                                # Angular 22 SPA (see client/README.md)
    ├── angular.json
    ├── package.json
    └── src/
        ├── environments/                  # Dev (http://localhost:8080/api) & prod ('') API URLs
        └── app/
            ├── app.routes.ts              # '/', '/game', '/game-over'
            ├── models/game-model.ts       # TypeScript DTOs & union types
            ├── Services/game-service.ts   # Signals, HTTP calls, event stream, sessionStorage recovery
            └── components/
                ├── level-select/          # Landing page + mini-map maze picker modal
                ├── maze-board/            # 20×15 camera viewport & Arrow/WASD controls
                ├── hud/                   # Compass, hearts, turn counter, gems, event flashes
                └── game-over/             # Score summary, Play Again & Main Menu
```

---

## Key Features

- **Strict Three-Layer Architecture:** `api` (REST controllers + DTOs) → `facade` (`GameFacade`) → `domain` (pure Java rules, zero `org.springframework.web` dependencies).
- **Difficulty & Mini-Map Selection:** Enter your player name, select `EASY`, `MEDIUM`, or `HARD`, and preview any of the 30 shipped mazes as a live mini-map before starting.
- **20×15 Viewport Camera:** Smoothly centers on the hero and clamps to maze bounds so large mazes (`hard-1..10`) remain readable.
- **Event-Driven Live HUD:** Displays remaining lives (hearts), hero `(x, y)` coordinates, turn number, collected gems, current difficulty, and a compass bearing (`000°–359°` + 8-point direction), with animated flashes for `LifeLost`, `GemCollected`, and `TeleportedThroughLoophole` events.
- **Session Recovery:** Persists `gameId` and `playerName` in `sessionStorage` so refreshing `/game` or `/game-over` restores the active session from `GET /api/games/{id}`.
- **Deterministic Replay:** All randomness (enemy placement, enemy movement, gem spawning) flows through `SeededRandomSource` implementing `RandomSource`—never `Math.random()`.

---

## REST API Documentation

Base URL (dev): `http://localhost:8080/api` · Interactive docs: `http://localhost:8080/swagger-ui.html`

| Method | Path | Request Body | Response | Description |
| --- | --- | --- | --- | --- |
| `GET` | `/api/mazes` | — | `200 OK` · `MazeInfo[]` | List all shipped mazes (`id`, `name`, `width`, `height`, `cells`). |
| `POST` | `/api/games` | `{ playerName, mazeId, level, seed? }` | `201 Created` · `GameStateDto` | Start a new game session (random seed generated if omitted). |
| `GET` | `/api/games/{id}` | — | `200 OK` · `GameStateDto` | Fetch current state of an active or finished session. |
| `POST` | `/api/games/{id}/moves` | `{ direction }` | `200 OK` · `{ state, events }` | Execute one turn (`UP`, `DOWN`, `LEFT`, `RIGHT`) and return emitted domain events. |
| `GET` | `/api/games/{id}/hud` | — | `200 OK` · `HudDto` | Fetch projected HUD (`lives`, `position`, `turn`, `bearingDegrees`, `gemsCollected`, `level`). |
| `POST` | `/api/games/{id}/restart` | — | `200 OK` · `GameStateDto` | Reset the session using its original maze, level, and seed. |
| `DELETE` | `/api/games/{id}` | — | `204 No Content` | Remove an active or finished session from `GameRegistry`. |

### Error Responses

All errors return a structured `ApiErrorResponse` JSON (`{ status, error, message, timestamp }`) via `GlobalExceptionHandler`:
- **`400 Bad Request`:** Illegal move (wall or out-of-bounds), blank/invalid request fields, malformed JSON, or unknown difficulty level.
- **`404 Not Found`:** Unknown `gameId` or missing maze file.
- **`409 Conflict`:** Move attempted after the game has ended (`WON` or `LOST`).

---

## Design Decisions & Assumptions

Where the project specification left behavior open, the team made the following explicit choices:

1. **Full Maze Visibility (No Fog-of-War):** The entire maze within the 20×15 clamped camera viewport is rendered to keep spatial navigation clear; the compass arrow still guides the player toward the nearest exit on large maps.
2. **Straight-Line Compass Bearing:** `Compass` computes the Euclidean bearing (`0°–359°`, 0° = North) from the hero's position to the nearest `EXIT` cell.
3. **Configurable Enemy Counts per Level:** `GameFacadeImpl` spawns seeded enemy counts scaled by difficulty: `EASY` (1–3), `MEDIUM` (2–4), `HARD` (3–6). Enemies are placed on reachable `FLOOR` cells away from the entrance by `EnemyPlacer`.
4. **Gem Spawning Parameters:** Configured in `LabyrinthConfig` with spawn probability `p = 0.15` per active turn and a board cap of `G = 3` simultaneous gems. Hero lives start at `3` and cap at `5`.
5. **In-Memory Session Store:** `GameRegistry` is a thread-safe Singleton (`ConcurrentHashMap` + `CopyOnWriteArrayList`) implementing `GameRepository`; persistence across server restarts is intentionally omitted per spec.
6. **Turn Order & Loophole Non-Retriggering:** Hero moves → cell effects apply (loophole teleports without re-triggering, well costs 1 life & respawns at entrance, gem grants +1 life up to 5, exit wins) → enemy collision check → enemies move via level strategy → collision re-check → gem spawn → events published to `EventBus`.

---

## Testing, Coverage & Javadoc

### Backend (`server/`)

```bash
cd server
mvn test             # Run JUnit 5 + Mockito + MockMvc tests
mvn verify           # Run tests and enforce JaCoCo >= 80% line coverage
mvn javadoc:javadoc  # Generate HTML Javadoc into target/site/apidocs/
```

### Frontend (`client/`)

```bash
cd client
npm run build        # Production build -> dist/frontend/
npm run test:ci      # Run Vitest unit tests once
```
