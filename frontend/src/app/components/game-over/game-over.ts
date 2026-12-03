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

  
}
