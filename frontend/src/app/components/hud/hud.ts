import { Component, OnInit } from '@angular/core';
import { HudData, MOCK_HUD } from '../../Mock/hud-data';
@Component({
  imports: [],
  selector: 'app-hud',
  styleUrl: './hud.css',
  templateUrl: './hud.html',
})
export class HUD {
  hud: HudData = MOCK_HUD;
  
  get heartLives(): boolean[]
  {
    return Array.from({length: this.hud.maxLives}, (__, i) => i < this.hud.lives);
  }

  get directionLabel(): string {
    const names = ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'];
    return names[Math.round(this.hud.bearingDegrees / 45) % 8];
  }

  // 45 -> "045°"
  get bearingText(): string {
    return String(Math.round(this.hud.bearingDegrees)).padStart(3, '0') + '°';
  }

  // level text: "MEDIUM" -> "Medium"
  get levelText(): string {
    return this.hud.level.charAt(0) + this.hud.level.slice(1).toLowerCase();
  }
}
