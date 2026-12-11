import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { GAMEOVER } from './game-over';
import { GameService } from '../../Services/game-service';
import { GameStateDto } from '../../models/game-model';
import { makeHud, makeState } from '../../testing/fixtures';
import { environment } from '../../../environments/environment';

const API = environment.apiUrl;

describe('GAMEOVER', () => {
  let fixture: ComponentFixture<GAMEOVER>;
  let component: GAMEOVER;
  let game: GameService;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [GAMEOVER],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    game = TestBed.inject(GameService);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    sessionStorage.clear();
  });

  afterEach(() => {
    fixture?.destroy();
    http.verify();
    vi.restoreAllMocks();
  });

  function create(state: GameStateDto | null = null, playerName = 'Moaz') {
    if (state) {
      game.state.set(state);
      game.playerName.set(playerName);
    }
    fixture = TestBed.createComponent(GAMEOVER);
    component = fixture.componentInstance;
    fixture.detectChanges();
    return { fixture, component };
  }

  function wonState(): GameStateDto {
    return makeState({
      status: 'WON',
      level: 'HARD',
      lives: 0,
      maxLives: 5,
      turn: 38,
      gemsCollected: 4,
      score: {
        gemsCollected: 4,
        turns: 38,
        livesRemaining: 0,
        elapsedSeconds: 412,
      },
    });
  }

  it('redirects home when there is no game to show', () => {
    create(null);
    expect(router.navigate).toHaveBeenCalledWith(['/']);
  });

  it('shows the victory screen and the final score', () => {
    create(wonState());
    const text = fixture.nativeElement.textContent as string;

    expect((fixture.nativeElement.querySelector('.won-span') as HTMLElement).textContent).toContain(
      'ESCAPED!',
    );
    expect((fixture.nativeElement.querySelector('.heading img') as HTMLImageElement).src).toContain(
      '/Game_Over/win-icon.svg',
    );
    expect(text).toContain('Player:');
    expect(text).toContain('Moaz');
    expect(text).toContain('GEMS COLLECTED');
    expect(text).toContain('4');
    expect(text).toContain('TURNS TAKEN');
    expect(text).toContain('38');
    expect(text).toContain('LIVES REMAINING');
    expect(text).toContain('0 / 5');
    expect(text).toContain('TIME ELAPSED');
    expect(text).toContain('06:52');
    expect(
      (fixture.nativeElement.querySelector('.player img') as HTMLImageElement).src,
    ).toContain('/Game_Over/HARD.svg');
  });

  it('shows the defeat screen', () => {
    create(makeState({ status: 'LOST', level: 'EASY' }));

    expect(
      (fixture.nativeElement.querySelector('.lose-span') as HTMLElement).textContent,
    ).toContain('GAME OVER');
    expect((fixture.nativeElement.querySelector('.heading img') as HTMLImageElement).src).toContain(
      '/Game_Over/lose-icon.svg',
    );
  });

  it('falls back to the game state when no score object is present', () => {
    create(makeState({ status: 'WON', turn: 7, gemsCollected: 2, lives: 4 }));

    expect(component.gameOver).toMatchObject({
      status: 'WON',
      gemsCollected: 2,
      turns: 7,
      livesRemaining: 4,
      elapsedSeconds: 0,
    });
    expect(component.time).toBe('00:00');
  });

  it('formats the elapsed time as mm:ss', () => {
    const state = makeState({
      status: 'WON',
      score: { gemsCollected: 0, turns: 0, livesRemaining: 3, elapsedSeconds: 65 },
    });
    create(state);

    expect(component.time).toBe('01:05');
  });

  it('restarts the game and returns to the board when Play Again is clicked', () => {
    create(wonState());

    component.playAgain();

    const post = http.expectOne({ method: 'POST', url: `${API}/games/game-1/restart` });
    expect(post.request.body).toEqual({});
    post.flush(makeState({ status: 'IN_PROGRESS' }));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());

    expect(router.navigate).toHaveBeenCalledWith(['/game']);
    expect(game.state()?.status).toBe('IN_PROGRESS');
  });

  it('does not navigate when the restart request fails', () => {
    create(wonState());

    component.playAgain();
    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/restart` })
      .flush({ message: 'Server unavailable.' }, { status: 500, statusText: 'Server Error' });

    expect(router.navigate).not.toHaveBeenCalled();
    expect(game.error()).toBe('Server unavailable.');
  });

  it('clears the game and returns to the landing page from Main Menu', () => {
    create(wonState());
    sessionStorage.setItem('gameId', 'game-1');

    component.mainMenu();

    http
      .expectOne({ method: 'DELETE', url: `${API}/games/game-1` })
      .flush(null, { status: 204, statusText: 'No Content' });

    expect(router.navigate).toHaveBeenCalledWith(['/']);
    expect(game.state()).toBeNull();
    expect(sessionStorage.getItem('gameId')).toBeNull();
  });

  it('restores a finished game from session storage', () => {
    sessionStorage.setItem('gameId', 'game-1');
    sessionStorage.setItem('playerName', 'Moaz');

    fixture = TestBed.createComponent(GAMEOVER);
    component = fixture.componentInstance;
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: `${API}/games/game-1` }).flush(wonState());
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud({ level: 'HARD' }));
    fixture.detectChanges();

    expect(router.navigate).not.toHaveBeenCalled();
    expect((fixture.nativeElement.querySelector('.won-span') as HTMLElement).textContent).toContain(
      'ESCAPED!',
    );
  });
});
