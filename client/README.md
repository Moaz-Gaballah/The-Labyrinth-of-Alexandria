# The Labyrinth of Alexandria — Frontend

The Angular 22 client for **The Labyrinth of Alexandria**, a maze-escape game. It renders the
landing/level-select screen (with mini-map maze selection), the viewport-tracked maze board,
the live in-game HUD, and the game-over summary, communicating with the Spring Boot REST API
for all game logic.

## Tech stack

| Area | Technology |
| --- | --- |
| Framework | Angular 22.3 (standalone components, signals, `computed`, `effect`) |
| Language | TypeScript 6 |
| HTTP | `HttpClient` + RxJS 7.8 |
| Styling | Tailwind CSS 4 + per-component CSS |
| Tests | Vitest via the Angular unit-test builder |

---

## Getting started

### Prerequisites

- **Node.js LTS** (v20 or newer recommended) and **npm**
- The backend running at `http://localhost:8080` (see the root README / `server/`)

### Install

```bash
cd client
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

Output is written to `dist/frontend/`. The production build is minified and hashed for deployment.

### Tests

```bash
npm test        # runs Vitest in watch mode
npm run test:ci # runs Vitest once (CI mode)
```

### All npm scripts

| Script | Command | Purpose |
| --- | --- | --- |
| `npm start` | `ng serve` | Dev server on port 4200 |
| `npm run build` | `ng build` | Production build |
| `npm run watch` | `ng build --watch --configuration development` | Rebuild on change |
| `npm test` | `ng test` | Run Vitest unit tests |
| `npm run test:ci` | `ng test --watch=false` | Single-run unit tests |
| `npm run ng` | `ng` | Run any Angular CLI command |

---

## Backend connection & environments

The API base URL is configured via Angular environment files (no hardcoded URLs in services):

- **Development (`ng serve`):** `src/environments/environment.development.ts` (`apiUrl: 'http://localhost:8080/api'`), swapped in automatically via `fileReplacements` in `angular.json`.
- **Production (`ng build`):** `src/environments/environment.ts` (`apiUrl: ''`, relative same-origin URLs).

The frontend expects these endpoints (prefixed by `environment.apiUrl`):

| Method | Endpoint | Used by |
| --- | --- | --- |
| `GET` | `/api/mazes` | Load available mazes (including `cells[][]` for mini-maps) |
| `POST` | `/api/games` | Start a new game (`{ playerName, mazeId, level, seed? }`) |
| `GET` | `/api/games/{gameId}` | Restore an active game after a page refresh |
| `POST` | `/api/games/{gameId}/moves` | Move the hero (`{ direction }`) |
| `GET` | `/api/games/{gameId}/hud` | Refresh the HUD after each state change |
| `POST` | `/api/games/{gameId}/restart` | Restart the same maze and level after game over |
| `DELETE` | `/api/games/{gameId}` | Clean up abandoned or finished games on the server |

> The backend must allow CORS from `http://localhost:4200` during development.
> If `/api/mazes` fails to load, the maze selection modal displays the error and a **Retry** button.

---

## Project structure

```text
client/
├── public/                              # Static assets served at the site root
│   ├── landing_page/                    # Title, level buttons, soundtrack, hover SFX, speaker icons
│   ├── Maze/                            # Maze tiles (WALL, FLOOR, ENTRANCE, EXIT, WELL, LOOPHOLE,
│   │                                    #   PLAYER, GUARDIAN, GEM)
│   ├── HUD/                             # Compass dial/arrow, hearts, gem icon
│   └── Game_Over/                       # Win/lose icons, level badges, stat icons
├── src/
│   ├── environments/
│   │   ├── environment.ts               # Production config (apiUrl: '')
│   │   └── environment.development.ts   # Development config (apiUrl: 'http://localhost:8080/api')
│   ├── index.html                       # HTML shell + Google Fonts
│   ├── main.ts                          # Bootstraps App with appConfig
│   ├── styles.css                       # Global styles (imports Tailwind)
│   └── app/
│       ├── app.ts                       # Root component
│       ├── app.html / app.css
│       ├── app.config.ts                # Providers: router, HttpClient, global error listeners
│       ├── app.routes.ts                # Route table
│       ├── components/
│       │   ├── level-select/            # Landing page + mini-map maze picker modal
│       │   ├── maze-board/              # 20x15 camera viewport + keyboard movement
│       │   ├── hud/                     # Lives, compass, turn, position, gems, event flashes
│       │   └── game-over/               # Win/lose summary, Play Again & Main Menu
│       ├── Services/
│       │   └── game-service.ts          # Single source of truth for API, signals & sessionStorage
│       ├── models/
│       │   └── game-model.ts            # DTOs used by the service and components
│       └── Mock/                        # Local fixtures used during UI development
├── angular.json                         # Angular build/serve/test configuration
├── package.json
└── tsconfig*.json
```

---

## Application flow

Routes are defined in `src/app/app.routes.ts`:

| Path | Component | Screen |
| --- | --- | --- |
| `''` | `LEVELSELECT` | Landing page / choose name, difficulty, and maze mini-map |
| `game` | `MAZEBOARD` | Active maze with HUD |
| `game-over` | `GAMEOVER` | Results summary |
| `**` | — | Redirects to `''` |

Typical flow:

1. `LEVELSELECT` fetches the maze list (`GET /mazes`). The player enters a name and clicks a difficulty gate, opening the **Choose Your Labyrinth** modal with mini-map previews.
2. Selecting a maze card calls `GameService.startGame()` (with a `starting` guard to prevent double-clicks) and navigates to `/game`.
3. `MAZEBOARD` renders the 20×15 camera viewport and sends moves on Arrow/WASD keys; `HUD` listens to `GameService` signals and `events$` for flash effects.
4. Refreshing `/game` or `/game-over` calls `GameService.restoreGame()` using `sessionStorage` (`GET /games/{id}`), redirecting to `/` only if no valid session exists.
5. When `status` becomes `WON` or `LOST`, `MAZEBOARD` redirects to `/game-over` after 1.2s.
6. On `GAMEOVER`, **PLAY AGAIN** calls `game.restart()` and returns to `/game`; **MAIN MENU** calls `game.clearGame()` (`DELETE /games/{id}` + clears `sessionStorage`) and returns to `/`.

---

## Components

### `App` (`src/app/app.ts`)

Root shell hosting `<router-outlet>`.

### `LEVELSELECT` (`components/level-select/level-select.ts`)

Landing screen with title, name input, three difficulty gates, mini-map maze modal, and audio controls.

| Member | Description |
| --- | --- |
| `ngOnInit()` / `fetchMazes()` | Loads mazes via `game.loadMaze()`, tracks `loadingMazes`, and supports retrying on error. |
| `chooseLevel(level)` | Saves `selectedLevel` and opens the mini-map selection modal (`showMazeModal`). |
| `selectMaze(id)` | Guarded by `starting` to prevent duplicate `POST /games` calls; starts the game and navigates to `/game`. |
| `closeModal()` | Closes the maze selection modal. |
| `onName(event)` | Keeps `playerName` in sync with the input. |
| `onHover(level)` / `toggleMusic()` / `playHoverSound()` | Gate glow and audio controls; `ngOnDestroy()` pauses BGM. |

### `MAZEBOARD` (`components/maze-board/maze-board.ts`)

Renders the maze inside a clamped 20×15 camera viewport and handles movement.

| Member | Description |
| --- | --- |
| `camera` | `computed` viewport (`viewCols`, `viewRows`, `camX`, `camY`) centered on the hero. |
| `constructor()` | Calls `game.restoreGame()` if `state()` is null (redirects to `/` if unavailable). An `effect` watches `status` and navigates to `/game-over` after 1.2s when the game ends. |
| `onKey(event)` / `move(dir)` | `@HostListener` for Arrow keys and WASD; uses a `busy` flag reset in `finalize()` to prevent overlapping move requests. |
| `hasGem(x, y)` / `isEnemy(x, y)` / `isHero(x, y)` | Coordinate helpers for rendering entity overlays. |

### `HUD` (`components/hud/hud.ts`)

Side panel driven by `game.hud()` merged with `game.state()`, plus animated event flashes.

| Member | Description |
| --- | --- |
| `constructor()` | Subscribes to `game.events$` (`takeUntilDestroyed()`) to flash `life`, `gem`, or `teleport`, and clears any pending timer via `DestroyRef.onDestroy`. |
| `view` | `computed` merge of `hud()` and `state()` (`status`, `maxLives`). |
| `directionLabel` / `bearingText` | Formats `bearingDegrees` as an 8-point compass label (`N`, `NE`, …) and zero-padded degrees (`045°`). |
| `levelText` / `heartLives` | Formats level label and boolean array for filled/empty hearts. |

### `GAMEOVER` (`components/game-over/game-over.ts`)

Final results screen with **PLAY AGAIN** and **MAIN MENU** actions.

| Member | Description |
| --- | --- |
| `constructor()` | Restores the game via `game.restoreGame()` on refresh, or redirects to `/` if none exists. |
| `gameOver` / `time` | Normalizes final score stats and formats `elapsedSeconds` as `mm:ss`. |
| `playAgain()` | Calls `game.restart()` and navigates to `/game`. |
| `mainMenu()` | Calls `game.clearGame()` (`DELETE /games/{id}` + clears `sessionStorage`) and navigates to `/`. |

---

## `GameService` (`src/app/Services/game-service.ts`)

Root-level injectable service and **single source of truth** for game state and API calls.

### State

| Member | Type | Description |
| --- | --- | --- |
| `state` | `signal<GameStateDto \| null>` | Latest full game state. |
| `hud` | `signal<HudDto \| null>` | Latest HUD projection. |
| `error` | `signal<string \| null>` | Human-readable error shown by the UI. |
| `playerName` | `signal<string>` | Name entered on the landing page. |
| `events$` | `Subject<DomainEventDto>` | Emits domain events returned by each move. |

### Methods

| Method | Description |
| --- | --- |
| `loadMaze()` | `GET /mazes` — fetches available mazes for the mini-map picker. |
| `startGame(req)` | Deletes any previous active game, calls `POST /games`, stores `playerName`, and applies state. |
| `move(direction)` | `POST /games/{id}/moves` — applies new state, emits move events on `events$`, and refreshes HUD. |
| `restart()` | `POST /games/{id}/restart` — resets and applies the new state for the same maze/level. |
| `deleteGame(id)` | `DELETE /games/{id}` — best-effort cleanup (silently ignores cleanup errors). |
| `clearGame()` | Calls `deleteGame()`, clears `sessionStorage`, unsubscribes `hudSub`, and resets `state`/`hud`. |
| `restoreGame()` | Reads `gameId`/`playerName` from `sessionStorage` and calls `GET /games/{id}` to restore state. |
| `apply(state)` *(private)* | Updates `state`, clears `error`, persists to `sessionStorage`, and (re)subscribes to `GET /games/{id}/hud`. |
| `fail(error)` *(private)* | Maps HTTP failures (`400`, `404`, `409`, network) to friendly messages, sets `error`, and returns `EMPTY`. |

---

## Data models (`src/app/models/game-model.ts`)

| Type | Definition |
| --- | --- |
| `Direction` | `'UP' \| 'DOWN' \| 'LEFT' \| 'RIGHT'` |
| `Level` | `'EASY' \| 'MEDIUM' \| 'HARD'` |
| `GameStatus` | `'IN_PROGRESS' \| 'WON' \| 'LOST'` |
| `CellType` | `'WALL' \| 'FLOOR' \| 'ENTRANCE' \| 'EXIT' \| 'WELL' \| 'LOOPHOLE'` |
| `Position` | `{ x, y }` grid coordinates |
| `GameStateDto` | Full game snapshot: id, status, level, turn, lives, hero/enemies/gems positions, maze grid, max lives, optional score. |
| `HudDto` | HUD payload: lives, position, turn, `bearingDegrees`, gems, level. |
| `MazeSummaryDto` | `{ id, name, width, height, cells? }` |
| `StartGameRequest` | `{ playerName, mazeId, level, seed? }` |
| `DomainEventDto` | `{ type, payload }` — one event emitted per move. |
| `MoveResponse` | `{ state, events }` — returned by the move endpoint. |

---

## Assets

Assets in `public/` are served from `/`, e.g. `<img src="/Maze/WALL.svg">`. Maze tiles are named after the `CellType` value (`/Maze/{{ cell }}.svg`), with overlays for `GEM.svg`, `GUARDIAN.svg`, and `PLAYER.svg`.

---

## Troubleshooting

| Symptom | Fix |
| --- | --- |
| `Cannot reach the server.` | Start the backend on `localhost:8080` and confirm CORS allows `localhost:4200`. |
| `npm install` fails on Node version | Use the current Node.js LTS. |
| Refreshing `/game` redirects to `/` | Confirm the backend implements `GET /games/{id}` and `sessionStorage` is enabled. |
| Port 4200 in use | Run `ng serve --port 4300` (or any free port). |
