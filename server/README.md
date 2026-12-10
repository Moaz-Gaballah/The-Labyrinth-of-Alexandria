# The Labyrinth of Alexandria — Backend

The **Spring Boot 3.4.1 (Java 17)** server for **The Labyrinth of Alexandria**. It implements the complete game domain, turn-based engine, deterministic seeded randomness, difficulty strategies, event-driven HUD projection, and REST API consumed by the Angular client.

---

## Tech Stack

| Area | Technology |
| --- | --- |
| Language & Runtime | Java 17+ |
| Framework | Spring Boot 3.4.1 (`spring-boot-starter-web`, `spring-boot-starter-validation`) |
| API Docs | Springdoc OpenAPI / Swagger UI (`2.8.14`) |
| Build Tool | Maven (`pom.xml`) |
| Testing | JUnit 5, Mockito, Spring MockMvc |
| Coverage & Docs | JaCoCo (`0.8.12`, ≥ 80% line coverage check), `maven-javadoc-plugin` (`3.11.2`) |

---

## Getting Started

### Prerequisites

- **Java 17+** (JDK)
- **Maven 3.9+**

### Run the Server

```bash
cd server
mvn spring-boot:run
```

The server starts on **`http://localhost:8080`**, registers the shipped mazes in `GameRegistry`, and enables CORS for `http://localhost:4200`.

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### Build & Package

```bash
mvn clean package -DskipTests   # Builds target/labyrinth-0.0.1-SNAPSHOT.jar
```

### Tests, Coverage & Javadoc

```bash
mvn test               # Run JUnit 5 + Mockito + MockMvc tests and generate JaCoCo report
mvn verify             # Run tests and enforce >= 80% JaCoCo line coverage
mvn javadoc:javadoc    # Generate HTML Javadoc into target/site/apidocs/
```

The JaCoCo HTML report is written to `target/site/jacoco/index.html`.

---

## Architecture & Package Layout

The backend enforces a strict **three-layered architecture**:

```text
Presentation (api) ──▶ Service / Facade (facade) ──▶ Pure Java Domain (domain)
```

- **`domain`** has **zero** imports from `org.springframework.web` and can be executed and unit-tested with no Spring server running.
- **`facade`** (`GameFacade` / `GameFacadeImpl`) is the single entry point into the domain, hiding `GameEngine`, `GameRepository`, `LevelRegistry`, `MazeSource`, `EnemyFactory`, `EnemyPlacer`, `GemSpawner`, and `EventBus`.
- **`api`** (`GameController`, `GlobalExceptionHandler`, `api.dto.*`) handles HTTP routing, Bean Validation (`@Valid`), DTO conversion via `HudAdapter`, and structured JSON error responses.

```text
server/src/main/java/com/alexu/cse223/labyrinth/
├── LabyrinthApplication.java              # Spring Boot entry point
├── config/
│   └── LabyrinthConfig.java               # Bean wiring, CORS, shipped maze catalogue initializer
├── api/
│   ├── GameController.java                # @RestController under /api
│   ├── GlobalExceptionHandler.java        # @RestControllerAdvice (400, 404, 409 -> ApiErrorResponse)
│   └── dto/                               # CreateGameRequest, MoveRequest, MoveResponse,
│                                          # GameStateDto, HudDto, DomainEventDto, ApiErrorResponse
├── facade/
│   ├── GameFacade.java                    # Facade interface
│   └── GameFacadeImpl.java                # Coordinates session lifecycle, turns, HUD & restart
└── domain/
    ├── model/                             # Maze, MazeView, MazeInfo, Cell, Position, Direction,
    │                                      # Hero, Enemy, MovableEnemy, Guardian, Gem, GameState,
    │                                      # GameStatus, RandomSource, SeededRandomSource
    ├── creation/                          # MazeBuilder (Builder), EnemyFactory & GuardianFactory (Factory Method)
    ├── strategy/                          # EnemyMovementStrategy, LevelRegistry, MovementContext,
    │                                      # MovementRules, EnemyPlacer,
    │                                      # RandomWalkStrategy (EASY), GreedyChaseStrategy (MEDIUM),
    │                                      # ShortestPathChaseStrategy (HARD)
    ├── events/                            # EventBus, GameEventListener, GameEvent hierarchy,
    │                                      # HudProjector, HudState, EventLog, Compass
    ├── engine/                            # GameEngine, GemSpawner, IllegalMoveException, GameOverException
    ├── adapter/                           # MazeSource, JsonMazeSource, LegacyTextReader,
    │                                      # AsciiMazeParser, TextMazeAdapter, MazeValidator,
    │                                      # MazeResources, InvalidMazeException, HudAdapter, HudAdapterImpl
    └── repository/                        # GameRepository, GameRegistry (Singleton), SessionConfig
```

---

## Design Patterns Summary

| Pattern | Implementation | Role |
| --- | --- | --- |
| **Builder** | `MazeBuilder` | Constructs immutable `Maze` grids step-by-step with default `WALL` cells and bidirectional loophole pairs. |
| **Factory Method** | `EnemyFactory`, `GuardianFactory` | Centralizes enemy creation (`create(Position)`) so new enemy types can be added without modifying callers. |
| **Singleton** | `GameRegistry` | Thread-safe double-checked locking singleton holding live sessions, `SessionConfig`s, and the maze catalogue. |
| **Facade** | `GameFacade`, `GameFacadeImpl` | Single entry point for `GameController`; orchestrates engine, repository, strategies, spawner, and events. |
| **Observer** | `EventBus`, `GameEventListener`, `HudProjector`, `EventLog` | Decouples `GameEngine` from HUD projection and turn event logging. |
| **Strategy** | `EnemyMovementStrategy`, `RandomWalkStrategy`, `GreedyChaseStrategy`, `ShortestPathChaseStrategy`, `LevelRegistry` | Interchangeable enemy AI selected at runtime by `levelId`; adding a 4th level requires only a new `@Component` implementing `EnemyMovementStrategy`. |
| **Adapter** | `TextMazeAdapter`, `HudAdapterImpl` | Adapts legacy `.txt` ASCII mazes to `MazeSource` and internal domain models/events to REST DTOs (`GameStateDto`, `HudDto`). |

---

## REST API Endpoints

All routes are served under `/api`:

| Method | Path | Body / Params | Status Codes | Returns |
| --- | --- | --- | --- | --- |
| `GET` | `/api/mazes` | — | `200` | `List<MazeInfo>` (shipped mazes with `cells[][]`) |
| `POST` | `/api/games` | `{ playerName, mazeId, level, seed? }` | `201`, `400`, `404` | `GameStateDto` (includes generated `gameId`) |
| `GET` | `/api/games/{id}` | — | `200`, `400`, `404` | `GameStateDto` |
| `POST` | `/api/games/{id}/moves` | `{ direction }` | `200`, `400`, `404`, `409` | `MoveResponse` (`{ state, events }`) |
| `GET` | `/api/games/{id}/hud` | — | `200`, `400`, `404` | `HudDto` (`lives`, `position`, `turn`, `bearingDegrees`, `gemsCollected`, `level`) |
| `POST` | `/api/games/{id}/restart` | — | `200`, `400`, `404` | `GameStateDto` |
| `DELETE` | `/api/games/{id}` | — | `204`, `400`, `404` | Empty body |

---

## Shipped Mazes

Located in `server/src/main/resources/mazes/`:
- `easy-1.json` – `easy-10.json`
- `medium-1.json` – `medium-10.json`
- `hard-1.json` – `hard-10.json`
- `maze1.json`

Every maze is validated on load by `MazeValidator` (bounds `8 ≤ W, H ≤ 40`, exactly 1 `ENTRANCE`, at least 1 `EXIT`, all exits reachable from entrance via BFS, and valid paired `LOOPHOLE`s).
