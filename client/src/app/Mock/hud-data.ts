export interface HudData {
  status: 'IN_PROGRESS' | 'WON' | 'LOST';
  lives: number;          // 0..5
  maxLives: number;       // 5
  position: { x: number; y: number };
  turn: number;
  bearingDegrees: number; // 0 = up, clockwise
  gemsCollected: number;
  level: 'EASY' | 'MEDIUM' | 'HARD';
}

export const MOCK_HUD: HudData = {
  status: 'IN_PROGRESS',
  lives: 3,
  maxLives: 5,
  position: { x: 4, y: 7 },
  turn: 12,
  bearingDegrees: 45,     // pointing north-east
  gemsCollected: 2,
  level: 'MEDIUM',
};