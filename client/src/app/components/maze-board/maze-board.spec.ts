import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { MAZEBOARD } from './maze-board';
import { GameService } from '../../Services/game-service';
import { GameStateDto } from '../../models/game-model';
import { makeHud, makeMaze, makeMoveResponse, makeState } from '../../testing/fixtures';
import { environment } from '../../../environments/environment';

const API = environment.apiUrl;

describe('MAZEBOARD', () => {
  let fixture: ComponentFixture<MAZEBOARD>;
  let component: MAZEBOARD;
  let game: GameService;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [MAZEBOARD],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    game = TestBed.inject(GameService);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    (globalThis as unknown as { AudioContext: unknown }).AudioContext = class {
      state = 'running';
      currentTime = 0;
      destination = {};
      resume = vi.fn().mockResolvedValue(undefined);
      createOscillator = () => ({
        connect: vi.fn(),
        frequency: {
          setValueAtTime: vi.fn(),
          linearRampToValueAtTime: vi.fn(),
          exponentialRampToValueAtTime: vi.fn(),
        },
        start: vi.fn(),
        stop: vi.fn(),
        type: 'sine',
      });
      createGain = () => ({
        connect: vi.fn(),
        gain: { setValueAtTime: vi.fn(), exponentialRampToValueAtTime: vi.fn() },
      });
    };
    sessionStorage.clear();
  });

  afterEach(() => {
    fixture?.destroy();
    http.verify();
    vi.useRealTimers();
  });

  function create(state: GameStateDto | null = makeState()) {
    if (state) game.state.set(state);
    fixture = TestBed.createComponent(MAZEBOARD);
    component = fixture.componentInstance;
    fixture.detectChanges();
    return { fixture, component };
  }

  it('redirects home when there is no active game', () => {
    fixture = TestBed.createComponent(MAZEBOARD);
    fixture.detectChanges();

    expect(router.navigate).toHaveBeenCalledWith(['/']);
  });

  it('restores the game id saved in session storage after a refresh', () => {
    sessionStorage.setItem('gameId', 'game-1');
    fixture = TestBed.createComponent(MAZEBOARD);
    fixture.detectChanges();

    http
      .expectOne({ method: 'GET', url: `${API}/games/game-1` })
      .flush(makeState());
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
    fixture.detectChanges();

    expect(game.state()?.gameId).toBe('game-1');
    expect(router.navigate).not.toHaveBeenCalled();
    expect(fixture.nativeElement.querySelectorAll('.cell').length).toBe(15 * 13);
  });

  it('renders every cell in the grid', () => {
    create(makeState());
    expect(fixture.nativeElement.querySelectorAll('.cell').length).toBe(15 * 13);
  });

  it('draws the hero, guardian and gem overlays on their cells', () => {
    create(
      makeState({
        hero: { x: 2, y: 2 },
        enemies: [{ x: 3, y: 3 }],
        gems: [{ x: 4, y: 4 }],
      }),
    );

    const sources = Array.from(
      fixture.nativeElement.querySelectorAll('.layer') as NodeListOf<HTMLImageElement>,
    ).map((image) => image.getAttribute('src') ?? '');

    expect(sources).toContain('/Maze/PLAYER.svg');
    expect(sources).toContain('/Maze/GUARDIAN.svg');
    expect(sources).toContain('/Maze/GEM.svg');
  });

  it('reports gem, enemy and hero occupancy', () => {
    create(
      makeState({
        hero: { x: 2, y: 2 },
        enemies: [{ x: 3, y: 3 }],
        gems: [{ x: 4, y: 4 }],
      }),
    );

    expect(component.isHero(2, 2)).toBe(true);
    expect(component.isHero(1, 1)).toBe(false);
    expect(component.isEnemy(3, 3)).toBe(true);
    expect(component.isEnemy(4, 4)).toBe(false);
    expect(component.hasGem(4, 4)).toBe(true);
    expect(component.hasGem(3, 3)).toBe(false);
  });

  it('forms a 15x13 camera view for the small maze and clamps it at the entrance', () => {
    create(makeState());
    expect(component.camera()).toEqual({ viewCols: 15, viewRows: 13, camX: 0, camY: 0 });
  });

  it('follows the hero through a large maze', () => {
    create(makeState({ maze: makeMaze(39, 39), hero: { x: 20, y: 20 } }));
    expect(component.camera()).toEqual({ viewCols: 20, viewRows: 14, camX: 10, camY: 13 });
  });

  it('clamps the camera at the far edge of a large maze', () => {
    create(makeState({ maze: makeMaze(39, 39), hero: { x: 38, y: 38 } }));
    expect(component.camera()).toEqual({ viewCols: 20, viewRows: 14, camX: 19, camY: 25 });
  });

  it('uses the whole board when it is smaller than the viewport', () => {
    create(makeState({ maze: makeMaze(10, 10), hero: { x: 5, y: 5 } }));
    expect(component.camera()).toEqual({ viewCols: 10, viewRows: 10, camX: 0, camY: 0 });
  });

  it('sends a move and applies the returned state', () => {
    create(makeState());
    const next = makeState({ turn: 1, hero: { x: 2, y: 1 } });

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight' }));

    const request = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(request.request.body).toEqual({ direction: 'RIGHT' });
    request.flush(makeMoveResponse(next, [{ type: 'HeroMoved', payload: {} }]));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud({ position: { x: 2, y: 1 }, turn: 1 }));

    expect(game.state()).toEqual(next);
  });

  it('ignores a second move while the first request is in flight', () => {
    create(makeState());

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight' }));
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowDown' }));

    const request = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(request.request.body).toEqual({ direction: 'RIGHT' });
    request.flush(makeMoveResponse(makeState({ turn: 1 })));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
  });

  it('accepts another move after a failed move', () => {
    create(makeState());

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowUp' }));
    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({}, { status: 400, statusText: 'Bad Request' });

    expect(game.error()).toBe('Illegal move.');

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowDown' }));
    const retry = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(retry.request.body).toEqual({ direction: 'DOWN' });
    retry.flush(makeMoveResponse(makeState({ turn: 1 })));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
  });

  it('refuses to move after the game has ended', () => {
    create(makeState({ status: 'WON' }));
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowLeft' }));
    http.expectNone(`${API}/games/game-1/moves`);
  });

  it('maps ArrowRight to a RIGHT move', () => {
    create(makeState());

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight' }));

    const request = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(request.request.body).toEqual({ direction: 'RIGHT' });
    request.flush(makeMoveResponse(makeState({ turn: 1 })));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
  });

  it('maps ArrowUp to an UP move', () => {
    create(makeState());

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowUp' }));

    const request = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(request.request.body).toEqual({ direction: 'UP' });
    request.flush(makeMoveResponse(makeState({ turn: 1 })));
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
  });

  it('ignores unrelated keys', () => {
    create(makeState());

    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter' }));

    http.expectNone(`${API}/games/game-1/moves`);
  });

  it('redirects to the game-over screen 1.2s after the game ends', () => {
    vi.useFakeTimers();
    create(makeState());
    vi.clearAllMocks();

    game.state.set(makeState({ status: 'WON' }));
    fixture.detectChanges();
    vi.advanceTimersByTime(1200);

    expect(router.navigate).toHaveBeenCalledWith(['/game-over']);
  });

  it('keeps the board visible after the game has ended', () => {
    create(makeState({ status: 'LOST' }));

    expect(fixture.nativeElement.querySelectorAll('.cell').length).toBe(15 * 13);
  });
});
