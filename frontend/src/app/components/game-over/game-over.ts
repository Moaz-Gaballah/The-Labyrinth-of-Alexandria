import { Component, inject } from '@angular/core';
import { GameOverData, MOCK_GAME_OVER } from '../../Mock/game-over-data'
import { GameService } from '../../Services/game-service';
import { Router } from '@angular/router';

@Component({
  imports: [],
  selector: 'app-game-over',
  styleUrl: './game-over.css',
  templateUrl: './game-over.html',
})
export class GAMEOVER {
  game = inject(GameService);
  private router = inject(Router);

  constructor() {
    if (!this.game.state()) {
      this.game.restoreGame().subscribe(ok => {
        if (!ok) this.router.navigate(['/']);
      });
    }
  }

  get gameOver() {
    const s = this.game.state()!;
    return {
      status: s.status, playerName: this.game.playerName(), level: s.level,
      gemsCollected: s.score?.gemsCollected ?? s.gemsCollected, turns: s.score?.turns ?? s.turn,
      livesRemaining: s.score?.livesRemaining ?? s.lives, maxLives: s.maxLives,
      elapsedSeconds: s.score?.elapsedSeconds ?? 0
    };
  }

  get time(): string {
    const total = this.gameOver.elapsedSeconds;
    const mm = Math.floor(total / 60).toString().padStart(2, '0');
    const ss = (total % 60).toString().padStart(2, '0');
    return `${mm}:${ss}`;
  }

  playAgain() { this.game.restart().subscribe(() => this.router.navigate(['/game'])); }

  mainMenu() {
    this.game.clearGame();
    this.router.navigate(['/']);
  }
}
