import { AfterViewInit, Component, computed, ElementRef, inject, OnDestroy, OnInit, signal, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { GameService } from '../../Services/game-service';
import { Level, MazeSummaryDto } from '../../models/game-model';

@Component({
  imports: [],
  selector: 'app-level-select',
  styleUrl: './level-select.css',
  templateUrl: './level-select.html',
})
export class LEVELSELECT implements OnInit, OnDestroy {
  private router = inject(Router);
  game = inject(GameService);
  mazes = signal<MazeSummaryDto[]>([]);
  mazeId = signal('');
  playerName = signal('');
  selectedLevel = signal<Level | null>(null);
  showMazeModal = signal(false);
  loadingMazes = signal(false);
  starting = signal(false);
  filteredMazes = computed(() => {
    const level = this.selectedLevel();
    const all = this.mazes();
    if (!level) return all;
    const prefix = level.toLowerCase() + '-';
    return all.filter(m => m.id.startsWith(prefix));
  });

  ngOnInit(): void {
    this.fetchMazes();
  }

  fetchMazes() {
    this.loadingMazes.set(true);
    this.game.error.set(null);
    this.game.loadMaze()
      .pipe(finalize(() => this.loadingMazes.set(false)))
      .subscribe(m => {
        this.mazes.set(m);
        this.mazeId.set(m[0]?.id ?? '');
      });
  }

  ngOnDestroy() { this.bgm?.nativeElement?.pause(); }

  chooseLevel(level: Level) {
    this.selectedLevel.set(level);
    this.showMazeModal.set(true);
  }

  selectMaze(id: string) {
    const level = this.selectedLevel();
    if (!level || this.starting()) return;
    this.starting.set(true);
    this.mazeId.set(id);
    this.game.startGame({ playerName: this.playerName().trim() || "Adventurer", mazeId: id, level })
      .pipe(finalize(() => this.starting.set(false)))
      .subscribe(() => {
        this.showMazeModal.set(false);
        this.router.navigate(['/game']);
      });
  }

  closeModal() {
    this.showMazeModal.set(false);
  }

  onName(e: Event) {
  this.playerName.set((e.target as HTMLInputElement).value);
}

  @ViewChild('bgm') bgm!: ElementRef<HTMLAudioElement>;
  @ViewChild('hoverSfx') hoverSfx!: ElementRef<HTMLAudioElement>;

  isPlaying = signal(false);          // sound on/off, controlled only by the speaker button
  hovered = signal<Level | null>(null); // which gate is glowing

  levels: { id: Level; label: string; caption: string; image: string }[] = [
    { id: 'EASY',   label: 'Easy: The Explorer',     caption: 'The Explorer Level.',   image: '/landing_page/btn-easy.png' },
    { id: 'MEDIUM', label: 'Medium: The Adventurer', caption: 'The Adventurer Level.', image: '/landing_page/btn-medium.png' },
    { id: 'HARD',   label: 'Hard: The Fearless',     caption: 'The Fearless Level.',   image: '/landing_page/btn-hard.png' },
  ];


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