export interface GameOverData {
  status: 'WON' | 'LOST';
  playerName: string;
  level: 'EASY' | 'MEDIUM' | 'HARD';
  seed?: number;
  gemsCollected: number;
  turns: number;
  livesRemaining: number;
  maxLives: number;
  elapsedSeconds: number;
}


// Won game
export const MOCK_GAME_OVER: GameOverData = {
  status: 'WON',
  playerName: 'Ahmed',
  level: 'HARD',
  seed: 12345,
  gemsCollected: 4,
  turns: 38,
  livesRemaining: 2,
  maxLives: 5,
  elapsedSeconds: 412,     // 06:52
};

