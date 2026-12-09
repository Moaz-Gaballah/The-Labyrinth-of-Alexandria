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
}