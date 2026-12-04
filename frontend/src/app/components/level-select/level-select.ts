import { AfterViewInit, Component, ElementRef, inject, OnDestroy, signal, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
type Level = 'EASY' | 'MEDIUM' | 'HARD';
@Component({
  imports: [],
  selector: 'app-level-select',
  styleUrl: './level-select.css',
  templateUrl: './level-select.html',
})
export class LEVELSELECT {
  private router = inject(Router);

  @ViewChild('bgm') bgm!: ElementRef<HTMLAudioElement>;
  @ViewChild('hoverSfx') hoverSfx!: ElementRef<HTMLAudioElement>;

  isPlaying = signal(false);          // sound on/off, controlled only by the speaker button
  hovered = signal<Level | null>(null); // which gate is glowing

  levels: { id: Level; label: string; caption: string; image: string }[] = [
    { id: 'EASY',   label: 'Easy: The Explorer',     caption: 'The Explorer Level.',   image: '/landing_page/btn-easy.png' },
    { id: 'MEDIUM', label: 'Medium: The Adventurer', caption: 'The Adventurer Level.', image: '/landing_page/btn-medium.png' },
    { id: 'HARD',   label: 'Hard: The Fearless',     caption: 'The Fearless Level.',   image: '/landing_page/btn-hard.png' },
  ];

  chooseLevel(level: Level) {
    // Mock phase: the level travels in the URL (/game?level=EASY).
    // Later: call gameService.startGame(...) first, then navigate.
    this.router.navigate(['/game'], { queryParams: { level } });
  }

  onHover(level: Level) {
    this.hovered.set(level);
    this.playHoverSound();
  }

  toggleMusic() {
    const audio = this.bgm.nativeElement;

    if (audio.paused) {
      audio
        .play()
        .then(() => this.isPlaying.set(true))
        .catch(() => {}); // blocked by the browser, ignore
    } else {
      audio.pause();
      this.isPlaying.set(false);
    }
  }

  private playHoverSound() {
    if (!this.isPlaying()) return; // speaker is off -> no sound at all

    const sfx = this.hoverSfx.nativeElement;
    sfx.volume = 0.45;
    sfx.currentTime = 0;
    sfx.play().catch(() => {});
  }
}