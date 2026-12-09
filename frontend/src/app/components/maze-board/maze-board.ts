import { Component, computed, DestroyRef, effect, HostListener, inject } from '@angular/core';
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
  
  readonly maxViewCols = 20;
  readonly maxViewRows = 15;


  readonly camera = computed(() => {
    const s = this.state();
    if (!s) return { viewCols: 0, viewRows: 0, camX: 0, camY: 0 };

    const viewCols = Math.min(s.maze.width, this.maxViewCols);
    const viewRows = Math.min(s.maze.height, this.maxViewRows);

    const camX = Math.max(0, Math.min(s.hero.x - Math.floor(viewCols / 2), s.maze.width - viewCols));
    const camY = Math.max(0, Math.min(s.hero.y - Math.floor(viewRows / 2), s.maze.height - viewRows));

    return { viewCols, viewRows, camX, camY };
  });


  
  constructor() {
    if (!this.state()) {
      this.game.restoreGame().subscribe(ok => {
        if (!ok) this.router.navigate(['/']);
      });
    }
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
    const map: Record<string, Direction> = {
      ArrowUp: 'UP', ArrowDown: 'DOWN', ArrowLeft: 'LEFT', ArrowRight: 'RIGHT',
      w: 'UP', s: 'DOWN', a: 'LEFT', d: 'RIGHT',
      W: 'UP', S: 'DOWN', A: 'LEFT', D: 'RIGHT',
    };
    const dir = map[e.key];
    if (!dir) return;
    e.preventDefault();
    this.move(dir);
  }

  move(dir: Direction) {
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
