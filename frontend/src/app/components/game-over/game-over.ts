import { Component } from '@angular/core';
import {GameOverData, MOCK_GAME_OVER} from '../../Mock/game-over-data'

@Component({
  imports: [],
  selector: 'app-game-over',
  styleUrl: './game-over.css',
  templateUrl: './game-over.html',
})
export class GAMEOVER {
  gameOver : GameOverData = MOCK_GAME_OVER;

  get time(): string {
    const total = this.gameOver.elapsedSeconds;
    const mm = Math.floor(total / 60).toString().padStart(2, '0');
    const ss = (total % 60).toString().padStart(2, '0');
    return `${mm}:${ss}`;
  }
}
