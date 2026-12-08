# The Labyrinth of Alexandria

**The Labyrinth of Alexandria** is a maze-escape game built with a **Spring Boot (Java 17)** domain-driven backend and an **Angular 22** frontend. Players enter a labyrinth, collect gems, avoid patrolling guardians and wells, use loopholes to teleport, and navigate toward the exit using a live compass HUD.

---

## Features

- **Difficulty & Mini-Map Selection:** Enter your name, pick a difficulty (`EASY`, `MEDIUM`, `HARD`), and choose from available mazes rendered as live mini-map previews—with error handling and retry if the server is unreachable.
- **20×15 Viewport Camera:** Smoothly follows the hero through larger mazes without clipping past boundaries.
- **Live HUD:** Displays remaining hearts, turn counter, collected gems, compass direction & bearing (`000°–359°`), and animated flashes for `LifeLost`, `GemCollected`, and `TeleportedThroughLoophole` events.
- **Session Recovery:** Persists `gameId` and `playerName` in `sessionStorage` so refreshing `/game` or `/game-over` restores the active game state.
- **Clean Lifecycle Management:** Replays the exact maze/level on **Play Again**, or deletes the server session and returns to the landing screen on **Main Menu**.
- **Atmosphere:** Optional background soundtrack and hover sound effects on the landing page.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Backend** | Java 17, Spring Boot 3.4.1 (`spring-boot-starter-web`, `validation`), Maven, JaCoCo (80% line coverage threshold) |
| **Frontend** | Angular 22.3 (Standalone Components, Signals, `computed`, `effect`), RxJS 7.8, TypeScript 6.0, Vitest |

---

## Project Structure

```text
The-Labyrinth-of-Alexandria/
├── server/                                # Spring Boot backend (Java 17 + Maven)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/alexu/cse223/labyrinth/domain/
│       │   ├── adapter/                   # JSON/Text maze loaders & MazeValidator
│       │   ├── creation/                  # MazeBuilder, EnemyFactory, GuardianFactory
│       │   ├── engine/                    # GameEngine, GemSpawner
│       │   ├── events/                    # EventBus, Compass, HudProjector, DomainEvents
│       │   ├── model/                     # Maze, Hero, Guardian, Gem, Cell, GameState
│       │   └── strategy/                  # LevelRegistry, EnemyMovementStrategy (Random, Greedy, ShortestPath)
│       ├── facade/                        # GameFacade
│       └── test/                          # JUnit unit tests
└── frontend/                              # Angular 22 SPA
    ├── angular.json                       # Build & environment fileReplacements
    ├── package.json
    └── src/
        ├── environments/
        │   ├── environment.ts             # Production API URL ('')
        │   └── environment.development.ts # Dev API URL ('http://localhost:8080')
        └── app/
            ├── app.routes.ts              # '/', '/game', '/game-over'
            ├── models/game-model.ts       # DTOs & types
            ├── Services/game-service.ts   # Singleton state, signals, HTTP calls, sessionStorage
            └── components/
                ├── level-select/          # Landing page + mini-map maze picker modal
                ├── maze-board/            # Interactive grid, camera viewport, keyboard controls
                ├── hud/                   # Compass, hearts, turns, event flashes
                └── game-over/             # Final score summary, Play Again & Main Menu
```

---

## Getting Started

### 1. Backend (Spring Boot)

**Prerequisites:** Java 17+ and Maven.

```bash
cd server
mvn spring-boot:run
```

The backend runs on `http://localhost:8080` by default.

### 2. Frontend (Angular 22)

**Prerequisites:** Node.js LTS and npm.

```bash
cd frontend
npm ci
npm start
```

Open `http://localhost:4200` in your browser.

### Environment Configuration

API base URLs are configured outside application code:
- **Development (`ng serve`):** Uses `frontend/src/environments/environment.development.ts` (`http://localhost:8080`), wired via `fileReplacements` in `frontend/angular.json`.
- **Production (`ng build`):** Uses `frontend/src/environments/environment.ts` (`''`, same-origin relative paths).

---

## REST API Contract

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/mazes` | List available mazes (`id`, `name`, `width`, `height`, `cells`) |
| `POST` | `/games` | Start a new game (`{ playerName, mazeId, level, seed? }`) |
| `GET` | `/games/{id}` | Fetch current `GameStateDto` (used for refresh recovery) |
| `POST` | `/games/{id}/moves` | Execute a move (`{ direction }`) and return `{ state, events }` |
| `GET` | `/games/{id}/hud` | Fetch projected `HudDto` (`lives`, `position`, `turn`, `bearingDegrees`, `gemsCollected`, `level`) |
| `POST` | `/games/{id}/restart` | Reset the current game with the same maze and level |
| `DELETE` | `/games/{id}` | Clean up an abandoned or finished game session |

---

## Controls & Gameplay

- **Move:** `Arrow Keys` or `W` `A` `S` `D`
- **Cells:**
  - **Entrance / Exit:** Start and goal tiles (reach the Exit to win).
  - **Wall / Floor:** Impassable barriers and walkable paths.
  - **Well:** Hazard that costs a life.
  - **Loophole:** Teleports the hero to its paired loophole tile.
  - **Gems & Guardians:** Collect gems for score while evading patrolling guardians.

---

## Testing & Building

### Backend
```bash
cd server
mvn test      # Run unit tests
mvn verify    # Run tests + JaCoCo 80% coverage check
```

### Frontend
```bash
cd frontend
npm run build     # Production build -> dist/frontend
npm run test:ci   # Run Vitest unit tests once
```
