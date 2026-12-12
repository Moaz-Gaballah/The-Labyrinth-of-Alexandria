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
    if (!s) return { viewCols: 20, viewRows: 14, camX: 0, camY: 0 };
    const viewCols = Math.min(20, s.maze.width);
    const viewRows = Math.min(14, s.maze.height);
    const camX = Math.max(0, Math.min(s.maze.width - viewCols, s.hero.x - Math.floor(viewCols / 2)));
    const camY = Math.max(0, Math.min(s.maze.height - viewRows, s.hero.y - Math.floor(viewRows / 2)));
    return { viewCols, viewRows, camX, camY };
  });
  private busy = false;
  private timer?: ReturnType<typeof setTimeout>;
  private audioCtx?: AudioContext;

  constructor() {
    if (!this.state()) {
      this.game.restoreGame().subscribe(ok => {
        if (!ok) this.router.navigate(['/']);
      });
    }
    effect(() => {
      const s = this.state();
      if (s && s.status !== 'IN_PROGRESS' && !this.timer) {
        this.timer = setTimeout(() => this.router.navigate(['/game-over']), 1200);
      }
    });
    inject(DestroyRef).onDestroy(() => clearTimeout(this.timer));
    this.game.events$.subscribe(ev => this.playSfx(ev.type));
  }

  private playSfx(type: string) {
    try {
      const ctx = this.audioCtx ?? (this.audioCtx = new AudioContext());
      if (ctx.state === 'suspended') {
        void ctx.resume();
      }
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.connect(gain);
      gain.connect(ctx.destination);
      const now = ctx.currentTime;
      if (type === 'GemCollected') {
        osc.type = 'sine';
        osc.frequency.setValueAtTime(587, now);
        osc.frequency.setValueAtTime(880, now + 0.08);
        gain.gain.setValueAtTime(0.2, now);
        gain.gain.exponentialRampToValueAtTime(0.001, now + 0.25);
        osc.start(now);
        osc.stop(now + 0.25);
      } else if (type === 'LifeLost') {
        osc.type = 'sawtooth';
        osc.frequency.setValueAtTime(220, now);
        osc.frequency.linearRampToValueAtTime(90, now + 0.25);
        gain.gain.setValueAtTime(0.2, now);
        gain.gain.exponentialRampToValueAtTime(0.001, now + 0.28);
        osc.start(now);
        osc.stop(now + 0.28);
      } else if (type === 'TeleportedThroughLoophole') {
        osc.type = 'triangle';
        osc.frequency.setValueAtTime(300, now);
        osc.frequency.exponentialRampToValueAtTime(900, now + 0.2);
        gain.gain.setValueAtTime(0.18, now);
        gain.gain.exponentialRampToValueAtTime(0.001, now + 0.22);
        osc.start(now);
        osc.stop(now + 0.22);
      }
    } catch {
      // Ignore audio errors if blocked by browser autoplay policy
    }
  }

  @HostListener('window:keydown', ['$event'])
  onKey(e: KeyboardEvent) {
    const map: Record<string, Direction> =
      { ArrowUp: 'UP', ArrowDown: 'DOWN', ArrowLeft: 'LEFT', ArrowRight: 'RIGHT',
        W: 'UP', S: 'DOWN', A: 'LEFT', D: 'RIGHT',
        w: 'UP', s: 'DOWN', a: 'LEFT', d: 'RIGHT',
      };
    const dir = map[e.key];
    if (!dir) return;
    e.preventDefault();
    if (this.busy || this.state()?.status !== 'IN_PROGRESS') return;
    if (!this.audioCtx) {
      this.audioCtx = new AudioContext();
    }
    if (this.audioCtx.state === 'suspended') {
      void this.audioCtx.resume();
    }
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
