import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { LEVELSELECT } from './components/level-select/level-select';
import { MAZEBOARD } from './components/maze-board/maze-board';
import {GameStateDto} from './Mock/game-model';
import {MOCK_STATE} from './Mock/mock-data';
import { HUD } from './components/hud/hud';
import { GAMEOVER } from './components/game-over/game-over';

@Component({
  imports: [RouterOutlet, LEVELSELECT, MAZEBOARD, HUD, GAMEOVER],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('frontend');
  state: GameStateDto = MOCK_STATE
}
