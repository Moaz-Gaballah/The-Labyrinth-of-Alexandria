import { Component, input } from '@angular/core';
import { GameStateDto } from '../../Mock/game-model';

@Component({
  imports: [],
  selector: 'app-maze-board',
  styleUrl: './maze-board.css',
  templateUrl: './maze-board.html',
})
export class MAZEBOARD {
  state = input<GameStateDto>()

  
}
