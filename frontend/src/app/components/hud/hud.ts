import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { GameService } from '../../Services/game-service';
@Component({
  imports: [],
  selector: 'app-hud',
  styleUrl: './hud.css',
  templateUrl: './hud.html',
})
export class HUD {
  game = inject(GameService);
  flash = signal<'life' | 'gem' | 'teleport' | null>(null);
  private timer?: ReturnType<typeof setTimeout>;

  constructor() {
    this.game.events$.pipe(takeUntilDestroyed()).subscribe(event => {
      if (event.type === 'LifeLost') this.trigger('life');
      else if (event.type === 'GemCollected') this.trigger('gem');
      else if (event.type === 'TeleportedThroughLoophole') this.trigger('teleport');
    });
    inject(DestroyRef).onDestroy(() => clearTimeout(this.timer));
  }

  private trigger(kind: 'life' | 'gem' | 'teleport') {
    clearTimeout(this.timer);
    this.flash.set(kind);
    this.timer = setTimeout(() => this.flash.set(null), 600);
  }

  view = computed(() => {
    const h = this.game.hud(),
    s = this.game.state();
    if (!h || !s) return null;
    return { ...h, status: s.status, maxLives: s.maxLives };
  });

  get directionLabel() {
    const b = this.view()?.bearingDegrees ?? 0;
    return ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'][Math.round(b / 45) % 8];
  }
  get bearingText() {
    return String(Math.round(this.view()?.bearingDegrees ?? 0)).padStart(3, '0') + '°';
  }
  get levelText() {
    const l = this.view()?.level ?? '';
    return l.charAt(0) + l.slice(1).toLowerCase();
  }
  get heartLives(): boolean[] {
    const v = this.view();
    return v ? Array.from({ length: v.maxLives }, (_, i) => i < v.lives) : [];
  }
}
