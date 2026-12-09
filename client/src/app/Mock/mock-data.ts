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
  status: 'IN_PROGRESS',
  level: 'EASY',
  turn: 0,
  lives: 3,
  gemsCollected: 0,
  hero: { x: 1, y: 1 },
  enemies: [{ x: 4, y: 3 }, { x: 9, y: 7 }, { x: 11, y: 3 }],
  gems: [{ x: 9, y: 1 }, { x: 1, y: 7 }, { x: 12, y: 5 }],
  maze: {
    width: 15,
    height: 13,
    cells: [
      [W, W, W, W, W, W, W, W, W, W, W, W, W, W, W], // y = 0
      [W, N, F, F, F, F, W, F, F, F, F, F, F, F, W], // y = 1
      [W, F, W, W, W, F, W, F, W, W, W, W, W, F, W], // y = 2
      [W, F, W, F, F, F, W, L, W, F, F, F, W, F, W], // y = 3
      [W, F, W, F, W, W, W, W, W, F, W, F, W, F, W], // y = 4
      [W, F, W, F, F, O, F, F, F, F, W, F, F, F, W], // y = 5
      [W, F, W, W, W, W, W, W, W, F, W, W, W, F, W], // y = 6
      [W, F, F, F, W, F, F, F, F, F, W, F, F, F, W], // y = 7
      [W, W, W, F, W, F, W, W, W, W, W, F, W, F, W], // y = 8
      [W, F, F, F, W, F, F, F, F, L, W, F, W, F, W], // y = 9
      [W, F, W, W, W, W, W, F, W, W, W, F, W, F, W], // y = 10
      [W, F, F, F, F, F, F, F, W, F, F, O, F, X, W], // y = 11
      [W, W, W, W, W, W, W, W, W, W, W, W, W, W, W], // y = 12
    ],
    loopholePairs: [[{ x: 7, y: 3 }, { x: 9, y: 9 }]],
  },
};