import { Component, DestroyRef, effect, HostListener, inject, input } from '@angular/core';
import { GameStateDto } from '../../Mock/game-model';
import { MOCK_STATE } from '../../Mock/mock-data'
import { HUD } from '../hud/hud';
import { GameService } from '../../Services/game-service';
import { Router } from '@angular/router';
import { Direction } from '../../models/game-model';
import { finalize } from 'rxjs';

@Component({
  imports: [HUD],
  selector: 'app-maze-board',
  styleUrl: './maze-board.css',
  templateUrl: './maze-board.html',
})
export class MAZEBOARD {
  game = inject(GameService);
  private router = inject(Router);
  state = this.game.state;
  private busy = false;
  private timer?: ReturnType<typeof setTimeout>;
  
  constructor() {
    if (!this.state()) this.router.navigate(['/']);
    effect(() => {
      const s = this.state();
      if (s && s.status !== 'PLAYING' && !this.timer) {
        this.timer = setTimeout(() => this.router.navigate(['/game-over']), 1200);
      }
    });
    inject(DestroyRef).onDestroy(() => clearTimeout(this.timer));
  }

  @HostListener('window:keydown', ['$event'])
  onKey(e: KeyboardEvent) {
    const map: Record<string, Direction> =
      { ArrowUp: 'UP', ArrowDown: 'DOWN', ArrowLeft: 'LEFT', ArrowRight: 'RIGHT',
        w: 'UP', s: 'DOWN', a: 'LEFT', d: 'RIGHT',
        W: 'UP', S: 'DOWN', A: 'LEFT', D: 'RIGHT',
      };
    const dir = map[e.key];
    if (!dir) return;
    e.preventDefault();
    if (this.busy || this.state()?.status !== 'PLAYING') return;
    this.busy = true;
    this.game.move(dir).pipe(finalize(() => (this.busy = false))).subscribe();
  }

  hasGem(x: number, y: number): boolean {
    return !!this.state()?.gems.some(g => g.x == x && g.y == y) // the !! to convert any state to bolean !!undefined = false
  }

  isEnemy(x: number, y: number): boolean {
    return !!this.state()?.enemies.some(g => g.x == x && g.y == y)
  }

  isHero(x: number, y: number): boolean {
    return this.state()?.hero.x == x && this.state()?.hero.y == y
  }
}
