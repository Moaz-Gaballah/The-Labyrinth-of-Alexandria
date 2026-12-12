import { CellType, GameStateDto, HudDto, MazeSummaryDto, MoveResponse } from '../models/game-model';

/** Builds a simple, valid bordered grid with an entrance and an exit. */
export function makeCells(width: number, height: number): CellType[][] {
  return Array.from({ length: height }, (_, y) =>
    Array.from({ length: width }, (_, x) => {
      if (x === 0 || y === 0 || x === width - 1 || y === height - 1) return 'WALL';
      if (x === 1 && y === 1) return 'ENTRANCE';
      if (x === width - 2 && y === height - 2) return 'EXIT';
      return 'FLOOR';
    }),
  );
}

export function makeMaze(width = 15, height = 13) {
  return {
    width,
    height,
    cells: makeCells(width, height),
    loopholePairs: [],
  };
}

export function makeState(overrides: Partial<GameStateDto> = {}): GameStateDto {
  return {
    gameId: 'game-1',
    status: 'IN_PROGRESS',
    level: 'EASY',
    turn: 0,
    lives: 3,
    maxLives: 5,
    gemsCollected: 0,
    hero: { x: 1, y: 1 },
    enemies: [],
    gems: [],
    maze: makeMaze(),
    ...overrides,
  };
}

export function makeHud(overrides: Partial<HudDto> = {}): HudDto {
  return {
    status: 'IN_PROGRESS',
    lives: 3,
    maxLives: 5,
    position: { x: 1, y: 1 },
    turn: 0,
    bearingDegrees: 0,
    gemsCollected: 0,
    level: 'EASY',
    ...overrides,
  };
}

export function makeMazeSummary(
  id: string,
  name: string,
  width: number,
  height: number,
): MazeSummaryDto {
  return { id, name, width, height, cells: makeCells(width, height) };
}

export function makeMoveResponse(
  state: GameStateDto,
  events: MoveResponse['events'] = [],
): MoveResponse {
  return { state, events };
}
