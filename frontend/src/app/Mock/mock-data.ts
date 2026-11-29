import { CellType, GameStateDto } from './game-model';

// Short names so the grid below is easy to read
const W: CellType = 'WALL';
const F: CellType = 'FLOOR';
const N: CellType = 'ENTRANCE';
const X: CellType = 'EXIT';
const O: CellType = 'WELL';
const L: CellType = 'LOOPHOLE';

export const MOCK_STATE: GameStateDto = {
  gameId: 'mock-1',
  status: 'PLAYING',
  level: 'EASY',
  turn: 0,
  lives: 3,
  gemsCollected: 0,
  hero: { x: 1, y: 1 },
  enemies: [{ x: 4, y: 5 }],
  gems: [{ x: 2, y: 3 }],
  maze: {
    width: 8,
    height: 8,
    cells: [
      [W, W, W, W, W, W, W, W], // y = 0
      [W, N, F, F, F, F, F, W], // y = 1
      [W, F, W, W, F, W, F, W], // y = 2
      [W, F, F, O, F, L, F, W], // y = 3
      [W, W, F, W, W, W, F, W], // y = 4
      [W, F, F, F, F, W, F, W], // y = 5
      [W, L, W, W, F, F, X, W], // y = 6
      [W, W, W, W, W, W, W, W], // y = 7
    ],
    loopholePairs: [[{ x: 5, y: 3 }, { x: 1, y: 6 }]],
  },
};