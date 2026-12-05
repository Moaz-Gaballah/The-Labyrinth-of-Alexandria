# The Labyrinth of Alexandria — Frontend

The Angular client for **The Labyrinth of Alexandria**, a maze-escape game. It renders the
landing/level-select screen, the maze board, the in-game HUD, and the game-over summary, and it
talks to the Spring Boot REST API for all game logic.

## Tech stack

| Area | Technology |
| --- | --- |
| Framework | Angular 22 (standalone components, signals) |
| Language | TypeScript 6 |
| HTTP | `HttpClient` + RxJS |
| Styling | Tailwind CSS 4 + per-component CSS |
| Tests | Vitest via the Angular unit-test builder |

---

## Getting started

### Prerequisites

- **Node.js LTS** (v20 or newer recommended) and **npm**
- The backend running at `http://localhost:8080` (see the root README / `server/`)

### Install

```bash
cd frontend
npm ci          # clean, lockfile-based install
# or
npm install
```

### Run the dev server

```bash
npm start       # same as: ng serve
```

Open <http://localhost:4200>. The app reloads automatically when source files change.

If you have the Angular CLI installed globally you can also run `ng serve -o`.

### Build

```bash
npm run build   # production build (default configuration)
```

Output is written to `dist/`. The production build is minified and hashed for deployment.

### Tests

```bash
npm test        # runs the Vitest unit tests through ng test
```

### All npm scripts

| Script | Command | Purpose |
| --- | --- | --- |
| `npm start` | `ng serve` | Dev server on port 4200 |
| `npm run build` | `ng build` | Production build |
| `npm run watch` | `ng build --watch --configuration development` | Rebuild on change |
| `npm run ng` | `ng` | Run any Angular CLI command |

---

## Backend connection

The API base URL is hardcoded in `src/app/Services/game-service.ts`:

```ts
private api = 'http://localhost:8080';
```

The frontend expects these endpoints:

| Method | Endpoint | Used by |
| --- | --- | --- |
| `GET` | `/mazes` | Load available mazes on the level-select screen |
| `POST` | `/games` | Start a new game |
| `POST` | `/games/{gameId}/moves` | Move the hero (`{ direction }`) |
| `GET` | `/games/{gameId}/hud` | Refresh the HUD after each state change |
| `POST` | `/games/{gameId}/restart` | Restart after game over |

> The backend must allow CORS from `http://localhost:4200` during development.
> If the API is unreachable, the level-select screen displays **"Cannot reach the server."**

---

## Project structure

```text
frontend/
├── public/                     # Static assets served at the site root
│   ├── landing_page/           # Title, level buttons, soundtrack, hover SFX, speaker icons
│   ├── Maze/                   # Maze tiles (WALL, FLOOR, ENTRANCE, EXIT, WELL, LOOPHOLE,
│   │                           #   PLAYER, GUARDIAN, GEM)
│   ├── HUD/                    # Compass dial/arrow, hearts, gem icon
│   └── Game_Over/              # Win/lose icons, level badges, stat icons
├── src/
│   ├── index.html              # HTML shell + Google Fonts
│   ├── main.ts                 # Bootstraps App with appConfig
│   ├── styles.css              # Global styles (imports Tailwind)
│   └── app/
│       ├── app.ts              # Root component
│       ├── app.html / app.css
│       ├── app.config.ts       # Providers: router, HttpClient, global error listeners
│       ├── app.routes.ts       # Route table
│       ├── components/
│       │   ├── level-select/   # Landing page: name + level selection
│       │   ├── maze-board/     # Maze grid + keyboard movement
│       │   ├── hud/            # Lives, compass, turn, position, gems, level
│       │   └── game-over/      # Win/lose summary and "Play again"
│       ├── Services/
│       │   └── game-service.ts # Single source of truth for API + game state
│       ├── models/
│       │   └── game-model.ts   # DTOs used by the service
│       └── Mock/               # Local fixtures used during UI development
│           ├── game-model.ts
│           ├── mock-data.ts
│           ├── hud-data.ts
│           └── game-over-data.ts
├── angular.json                # Angular build/serve/test configuration
├── package.json
└── tsconfig*.json
```

---

## Application flow

Routes are defined in `src/app/app.routes.ts`:

| Path | Component | Screen |
| --- | --- | --- |
| `''` | `LEVELSELECT` | Landing page / choose name and level |
| `game` | `MAZEBOARD` | Active maze |
| `game-over` | `GAMEOVER` | Results summary |
| `**` | — | Redirects to `''` |

Typical flow:

1. `LEVELSELECT` loads the maze list, the player enters a name, and picks a difficulty.
2. `GameService.startGame()` creates the game and stores its state; the app navigates to `/game`.
3. `MAZEBOARD` renders the grid and sends moves on arrow keys; the HUD subscribes to the same service state.
4. When `status` becomes `WON` or `LOST`, `MAZEBOARD` redirects to `/game-over` after a short delay.
5. `GAMEOVER` reads the final score; **Play again** restarts and returns to the landing page.

The app uses **standalone components** (no NgModules), **signals** for reactive state, and **constructor
injection** via `inject()`.

---

## Components

### `App` (`src/app/app.ts`)

Root shell. Currently only hosts `<router-outlet>` so routed components render. Holds the app title signal.

### `LEVELSELECT` (`components/level-select/level-select.ts`)

Landing screen with the title, name input, three difficulty gates, and sound controls.

| Member | Description |
| --- | --- |
| `ngOnInit()` | Calls `game.loadMaze()` and stores the first maze id. |
| `chooseLevel(level)` | Starts a game with the typed name (defaults to `"Adventurer"`), then navigates to `/game`. |
| `onName(event)` | Keeps the `playerName` signal in sync with the input. |
| `onHover(level)` | Highlights a gate and plays the hover sound. |
| `toggleMusic()` | Plays/pauses the background music and updates `isPlaying`. |
| `playHoverSound()` | Plays the hover SFX only when sound is enabled. |
| `ngOnDestroy()` | Pauses background music when leaving the screen. |

### `MAZEBOARD` (`components/maze-board/maze-board.ts`)

Renders the maze cells and handles movement.

| Member | Description |
| --- | --- |
| `constructor()` | Redirects home if there is no game state. An `effect` watches `status` and redirects to `/game-over` shortly after the game ends. |
| `onKey(event)` | `@HostListener` for arrow keys; maps them to `UP/DOWN/LEFT/RIGHT` and calls `game.move()`. Uses a `busy` flag to prevent overlapping requests. |
| `hasGem(x, y)` | True if a gem is at the cell. |
| `isEnemy(x, y)` | True if an enemy is at the cell. |
| `isHero(x, y)` | True if the hero is at the cell. |

The template loops over `state().maze.cells`, draws a base tile per cell, then overlays gem,
guardian, and player sprites. Cell size is a fixed `48px` grid column.

### `HUD` (`components/hud/hud.ts`)

Side panel driven by `game.hud()` merged with `game.state()`.

| Member | Description |
| --- | --- |
| `view` | `computed` merge of the HUD and game state (adds `status` and `maxLives`); `null` until both exist. |
| `directionLabel` | Converts `bearingDegrees` to an 8-point compass label (`N`, `NE`, …). |
| `bearingText` | Formats the bearing as a zero-padded degrees string, e.g. `045°`. |
| `levelText` | Capitalizes the level name, e.g. `Medium`. |
| `heartLives` | Boolean array used to draw filled/empty hearts. |

### `GAMEOVER` (`components/game-over/game-over.ts`)

Final results screen.

| Member | Description |
| --- | --- |
| `constructor()` | Redirects home if there is no state to show. |
| `gameOver` | Getter that normalizes the final stats, preferring `state.score` fields when present. |
| `time` | Formats `elapsedSeconds` as `mm:ss`. |
| `playAgain()` | Calls `game.restart()`, then returns to the landing page. |

---

## `GameService` (`src/app/Services/game-service.ts`)

A root-level injectable service and the **single source of truth** for game state. Components
inject it and read its signals directly.

### State

| Member | Type | Description |
| --- | --- | --- |
| `state` | `signal<GameStateDto \| null>` | Latest full game state. |
| `hud` | `signal<HudDto \| null>` | Latest HUD data. |
| `error` | `signal<string \| null>` | Human-readable error shown by the UI. |
| `playerName` | `signal<string>` | Name entered on the landing page (used on the game-over card). |
| `events$` | `Subject<DomainEventDto>` | Emits domain events returned by each move. |

### Methods

| Method | Description |
| --- | --- |
| `loadMaze(): Observable<MazeSummaryDto[]>` | `GET /mazes` — available mazes for the level-select screen. |
| `startGame(req: StartGameRequest): Observable<GameStateDto>` | `POST /games` — stores the player name, applies the returned state, and fetches the HUD. |
| `move(direction: Direction): Observable<MoveResponse>` | `POST /games/{id}/moves` — applies the new state, emits each event on `events$`, and refreshes the HUD. Returns `EMPTY` if there is no active game. |
| `restart(): Observable<GameStateDto>` | `POST /games/{id}/restart` — resets and applies the new state. Returns `EMPTY` if there is no game. |
| `apply(state)` *(private)* | Sets `state`, clears the error, and (re)subscribes to the HUD endpoint. |
| `fail(error)` *(private)* | Maps HTTP failures to friendly messages (`Illegal move.`, `Game not found.`, `The game is already finished.`, `Cannot reach the server.`), stores them in `error`, and returns `EMPTY`. |

`move` is guarded so only one request runs at a time by `MAZEBOARD`; the service itself is stateless
apart from its signals.

---

## Data models (`src/app/models/game-model.ts`)

| Type | Definition |
| --- | --- |
| `Direction` | `'UP' \| 'DOWN' \| 'LEFT' \| 'RIGHT'` |
| `Level` | `'EASY' \| 'MEDIUM' \| 'HARD'` |
| `GameStatus` | `'PLAYING' \| 'WON' \| 'LOST'` |
| `CellType` | `'WALL' \| 'FLOOR' \| 'ENTRANCE' \| 'EXIT' \| 'WELL' \| 'LOOPHOLE'` |
| `Position` | `{ x, y }` grid coordinates |
| `GameStateDto` | Full game snapshot: id, status, level, turn, lives, hero/enemies/gems positions, maze grid, max lives, optional score. |
| `HudDto` | HUD payload: lives, position, turn, `bearingDegrees`, gems, level. |
| `MazeSummaryDto` | `{ id, name, width, height }` |
| `StartGameRequest` | `{ playerName, mazeId, level, seed? }` |
| `DomainEventDto` | `{ type, payload }` — one event emitted per move. |
| `MoveResponse` | `{ state, events }` — returned by the move endpoint. |

> **Note:** `src/app/Mock/game-model.ts` contains a smaller, older copy of the same types used by
> the mock data. New code should import from `src/app/models/game-model.ts`; the service and most
> components already do.

---

## Mock data (`src/app/Mock/`)

Fixtures used while building the UI without the backend:

- **`mock-data.ts`** — `MOCK_STATE`, a complete 15×13 maze with hero, enemies, gems, wells, and a loophole pair.
- **`hud-data.ts`** — `HudData` interface and `MOCK_HUD` sample values.
- **`game-over-data.ts`** — `GameOverData` interface and `MOCK_GAME_OVER` sample results.

These are reference data only; the live components read from `GameService`.

---

## Assets

Assets in `public/` are served from `/`, so templates reference them directly, e.g.
`<img src="/Maze/WALL.svg">`. Maze tiles are named after the `CellType` value, which lets the
template build the sprite path as `/Maze/{{ cell }}.svg`. Overlays use `GEM.svg`,
`GUARDIAN.svg`, and `PLAYER.svg`.

---

## Troubleshooting

| Symptom | Fix |
| --- | --- |
| `Cannot reach the server.` | Start the backend on `localhost:8080` and confirm CORS allows `localhost:4200`. |
| `npm install` fails on Node version | Use the current Node.js LTS. |
| Blank page after refresh on `/game` | State lives in memory only; reloading clears it and the board redirects to the landing page. |
| Port 4200 in use | `ng serve --port 4300` (or any free port). |
