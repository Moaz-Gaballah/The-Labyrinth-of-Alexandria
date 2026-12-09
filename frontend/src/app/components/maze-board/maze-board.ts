import { Component, computed, DestroyRef, effect, HostListener, inject, input } from '@angular/core';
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
  camera = computed(() => {
    const s = this.state();
    if (!s) return { viewCols: 11, viewRows: 9, camX: 0, camY: 0 };
    const viewCols = Math.min(11, s.maze.width);
    const viewRows = Math.min(9, s.maze.height);
    const camX = Math.max(0, Math.min(s.maze.width - viewCols, s.hero.x - Math.floor(viewCols / 2)));
    const camY = Math.max(0, Math.min(s.maze.height - viewRows, s.hero.y - Math.floor(viewRows / 2)));
    return { viewCols, viewRows, camX, camY };
  });
  private busy = false;
  private timer?: ReturnType<typeof setTimeout>;

  constructor() {
    if (!this.state()) this.router.navigate(['/']);
    effect(() => {
      const s = this.state();
      if (s && s.status !== 'IN_PROGRESS' && !this.timer) {
        this.timer = setTimeout(() => this.router.navigate(['/game-over']), 1200);
      }
    });
    inject(DestroyRef).onDestroy(() => clearTimeout(this.timer));
  }

  @HostListener('window:keydown', ['$event'])
  onKey(e: KeyboardEvent) {
    const map: Record<string, Direction> =
      { ArrowUp: 'UP', ArrowDown: 'DOWN', ArrowLeft: 'LEFT', ArrowRight: 'RIGHT' };
    const dir = map[e.key];
    if (!dir) return;
    e.preventDefault();
    if (this.busy || this.state()?.status !== 'IN_PROGRESS') return;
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
