import { AfterViewInit, Component, ElementRef, inject, OnDestroy, signal, ViewChild } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  imports: [],
  selector: 'app-level-select',
  styleUrl: './level-select.css',
  templateUrl: './level-select.html',
})
export class LEVELSELECT implements AfterViewInit, OnDestroy {
  @ViewChild('bgm') bgm!: ElementRef<HTMLAudioElement>;
  @ViewChild('hoverSfx') hoverSfx!: ElementRef<HTMLAudioElement>;

  isPlaying = signal(false);

  private router = inject(Router);

chooseLevel(level: 'EASY' | 'MEDIUM' | 'HARD') {
  this.router.navigate(['/game'], { queryParams: { level } });
}

  private startOnFirstClick = () => {
    const audio = this.bgm?.nativeElement;
    if (!audio || !audio.paused) return;

    audio
      .play()
      .then(() => this.isPlaying.set(true))
      .catch((err) => console.error('Audio play failed:', err));

    document.removeEventListener('click', this.startOnFirstClick);
  };

  ngAfterViewInit() {
    document.addEventListener('click', this.startOnFirstClick);
    if (this.hoverSfx?.nativeElement) {
      this.hoverSfx.nativeElement.volume = 0.45;
    }
  }

  playHoverSound() {
    const sfx = this.hoverSfx?.nativeElement;
    if (!sfx) return;

    sfx.currentTime = 0;
    sfx.play().catch(() => {
      // Ignore autoplay block before the first user interaction
    });
  }

  toggleMusic() {
    const audio = this.bgm?.nativeElement;
    if (!audio) return;

    document.removeEventListener('click', this.startOnFirstClick);

    if (audio.paused) {
      audio
        .play()
        .then(() => this.isPlaying.set(true))
        .catch((err) => console.error('Audio play failed:', err));
    } else {
      audio.pause();
      this.isPlaying.set(false);
    }
  }

  speaker_toggle() {
    this.toggleMusic();
  }

  ngOnDestroy() {
    document.removeEventListener('click', this.startOnFirstClick);
  }
}