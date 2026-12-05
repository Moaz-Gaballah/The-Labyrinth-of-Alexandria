import { Component, computed, inject, OnInit } from '@angular/core';
import { HudData, MOCK_HUD } from '../../Mock/hud-data';
import { GameService } from '../../Services/game-service';
@Component({
  imports: [],
  selector: 'app-hud',
  styleUrl: './hud.css',
  templateUrl: './hud.html',
})
export class HUD {
  game = inject(GameService);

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
