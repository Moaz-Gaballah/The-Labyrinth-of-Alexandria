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

  hasGem(x:number, y:number) : boolean
  {
    return !!this.state()?.gems.some(g => g.x == x && g.y == y) // the !! to convert any state to bolean !!undefined = false
  }

  isEnemy(x:number, y:number): boolean
  {
    return !!this.state()?.enemies.some(g => g.x == x && g.y == y)
  }

  isHero(x:number, y:number): boolean
  {
    return this.state()?.hero.x == x && this.state()?.hero.y == y
  }
}
