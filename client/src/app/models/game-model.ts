export type Direction = 'UP' | 'DOWN' | 'LEFT' | 'RIGHT';
export type Level = 'EASY' | 'MEDIUM' | 'HARD';
export type GameStatus = 'IN_PROGRESS' | 'WON' | 'LOST';
export type CellType = 'WALL' | 'FLOOR' | 'ENTRANCE' | 'EXIT' | 'WELL' | 'LOOPHOLE';

export interface Position {
  x: number;
  y: number;
}

export interface GameStateDto {
  gameId: string;
  status: GameStatus;
  level: Level;
  turn: number;
  lives: number;
  gemsCollected: number;
  hero: Position;
  enemies: Position[];
  gems: Position[];
  maze: {
    width: number;
    height: number;
    cells: CellType[][];
    loopholePairs?: Position[][];
  };
  maxLives: number;      
  score?: {               
    gemsCollected: number;
    turns: number;
    livesRemaining: number;
    elapsedSeconds: number;
  };
}

export interface HudDto {
  status: GameStatus;
  lives: number;
  maxLives: number;
  position: Position;
  turn: number;
  bearingDegrees: number;
  gemsCollected: number;
  level: Level;
}

export interface MazeSummaryDto { id: string; name: string; width: number; height: number; cells?: CellType[][]; }
export interface StartGameRequest { playerName: string; mazeId: string; level: Level; seed?: number; }
export interface DomainEventDto { type: string; payload: Record<string, unknown>; }
export interface MoveResponse { state: GameStateDto; events: DomainEventDto[]; }