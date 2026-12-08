import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { GameService } from './game-service';
import { DomainEventDto, MazeSummaryDto } from '../models/game-model';
import { environment } from '../../environments/environment';
import { makeHud, makeState } from '../testing/fixtures';

const API = environment.apiUrl;

describe('GameService', () => {
  let service: GameService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(GameService);
    http = TestBed.inject(HttpTestingController);
    sessionStorage.clear();
  });

  afterEach(() => {
    http.verify();
  });

  it('is created without an active game', () => {
    expect(service).toBeTruthy();
    expect(service.state()).toBeNull();
    expect(service.hud()).toBeNull();
    expect(service.error()).toBeNull();
  });

  it('loads the maze catalogue', () => {
    const mazes: MazeSummaryDto[] = [
      { id: 'catacombs', name: 'Catacombs', width: 15, height: 13 },
      { id: 'burial-chambers', name: 'Burial Chambers', width: 39, height: 39 },
    ];
    let received: MazeSummaryDto[] | undefined;

    service.loadMaze().subscribe((result) => (received = result));

    const request = http.expectOne(`${API}/mazes`);
    expect(request.request.method).toBe('GET');
    request.flush(mazes);

    expect(received).toEqual(mazes);
    expect(service.error()).toBeNull();
  });

  it('reports an error when the maze catalogue cannot be loaded', () => {
    service.loadMaze().subscribe();

    http
      .expectOne(`${API}/mazes`)
      .flush({ message: 'Catalogue unavailable.' }, { status: 500, statusText: 'Server Error' });

    expect(service.error()).toBe('Catalogue unavailable.');
  });

  it('starts a game, stores the player name and fetches the HUD', () => {
    const request = {
      playerName: 'Moaz',
      mazeId: 'burial-chambers',
      level: 'HARD' as const,
      seed: 42,
    };
    const state = makeState({ level: 'HARD' });
    const hud = makeHud({ level: 'HARD' });
    let received = null;

    service.startGame(request).subscribe((result) => (received = result));

    const post = http.expectOne({ method: 'POST', url: `${API}/games` });
    expect(post.request.body).toEqual(request);
    post.flush(state, { status: 201, statusText: 'Created' });

    http.expectOne(`${API}/games/game-1/hud`).flush(hud);

    expect(received).toEqual(state);
    expect(service.state()).toEqual(state);
    expect(service.hud()).toEqual(hud);
    expect(service.playerName()).toBe('Moaz');
    expect(service.error()).toBeNull();
    expect(sessionStorage.getItem('gameId')).toBe('game-1');
    expect(sessionStorage.getItem('playerName')).toBe('Moaz');
  });

  it('deletes the previous game before starting a new one', () => {
    service.state.set(makeState());
    service.startGame({ playerName: 'Moaz', mazeId: 'catacombs', level: 'EASY' }).subscribe();

    const deletion = http.expectOne({ method: 'DELETE', url: `${API}/games/game-1` });
    deletion.flush(null, { status: 204, statusText: 'No Content' });

    const post = http.expectOne({ method: 'POST', url: `${API}/games` });
    post.flush(makeState({ gameId: 'game-2' }), { status: 201, statusText: 'Created' });
    http.expectOne(`${API}/games/game-2/hud`).flush(makeHud());

    expect(service.state()?.gameId).toBe('game-2');
  });

  it('does not keep a game when starting it fails', () => {
    service.startGame({ playerName: 'Moaz', mazeId: 'catacombs', level: 'EASY' }).subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games` })
      .flush({ message: 'Unknown maze.' }, { status: 404, statusText: 'Not Found' });

    expect(service.state()).toBeNull();
    expect(service.error()).toBe('Unknown maze.');
    http.expectNone(`${API}/games/game-1/hud`);
  });

  it('rejects moves when there is no active game', () => {
    const next = vi.fn();
    service.move('UP').subscribe(next);

    expect(next).not.toHaveBeenCalled();
    http.expectNone(`${API}/games/game-1/moves`);
  });

  it('sends a move, applies the new state and emits every domain event', () => {
    const oldState = makeState();
    const newState = makeState({ turn: 1, hero: { x: 2, y: 1 } });
    const events: DomainEventDto[] = [
      { type: 'HeroMoved', payload: { from: { x: 1, y: 1 }, to: { x: 2, y: 1 } } },
      { type: 'GemCollected', payload: { position: { x: 2, y: 1 } } },
    ];
    const emitted: DomainEventDto[] = [];
    service.state.set(oldState);
    service.events$.subscribe((event) => emitted.push(event));

    let received = null;
    service.move('RIGHT').subscribe((result) => (received = result));

    const post = http.expectOne({ method: 'POST', url: `${API}/games/game-1/moves` });
    expect(post.request.body).toEqual({ direction: 'RIGHT' });
    post.flush({ state: newState, events });

    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud({ turn: 1, position: { x: 2, y: 1 } }));

    expect(received).toEqual({ state: newState, events });
    expect(service.state()).toEqual(newState);
    expect(emitted).toEqual(events);
    expect(service.error()).toBeNull();
  });

  it('maps a 400 move error to "Illegal move."', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({}, { status: 400, statusText: 'Bad Request' });

    expect(service.error()).toBe('Illegal move.');
  });

  it('maps a 404 move error to "Game not found."', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({}, { status: 404, statusText: 'Not Found' });

    expect(service.error()).toBe('Game not found.');
  });

  it('maps a 409 move error to "The game is already finished."', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({}, { status: 409, statusText: 'Conflict' });

    expect(service.error()).toBe('The game is already finished.');
  });

  it('maps a transport failure to "Cannot reach the server."', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .error(new ProgressEvent('error'));

    expect(service.error()).toBe('Cannot reach the server.');
  });

  it('prefers the server message over the status fallback', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();

    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({ message: 'The wall is solid.' }, { status: 400, statusText: 'Bad Request' });

    expect(service.error()).toBe('The wall is solid.');
  });

  it('restarts the current game and refreshes the HUD', () => {
    service.state.set(makeState({ status: 'WON', turn: 12 }));
    const reset = makeState({ turn: 0 });
    const hud = makeHud();

    let received = null;
    service.restart().subscribe((result) => (received = result));

    const post = http.expectOne({
      method: 'POST',
      url: `${API}/games/game-1/restart`,
    });
    expect(post.request.body).toEqual({});
    post.flush(reset);
    http.expectOne(`${API}/games/game-1/hud`).flush(hud);

    expect(received).toEqual(reset);
    expect(service.state()).toEqual(reset);
    expect(service.hud()).toEqual(hud);
  });

  it('rejects restart when there is no game', () => {
    const next = vi.fn();
    service.restart().subscribe(next);

    expect(next).not.toHaveBeenCalled();
    http.expectNone(`${API}/games/game-1/restart`);
  });

  it('clears the previous error after a successful request', () => {
    service.state.set(makeState());
    service.move('UP').subscribe();
    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/moves` })
      .flush({}, { status: 400, statusText: 'Bad Request' });
    expect(service.error()).toBe('Illegal move.');

    service.restart().subscribe();
    http
      .expectOne({ method: 'POST', url: `${API}/games/game-1/restart` })
      .flush(makeState());
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());

    expect(service.error()).toBeNull();
  });

  it('deletes a game on the server', () => {
    const completed = vi.fn();
    service.deleteGame('game-1').subscribe({ complete: completed });

    const request = http.expectOne({ method: 'DELETE', url: `${API}/games/game-1` });
    request.flush(null, { status: 204, statusText: 'No Content' });

    expect(completed).toHaveBeenCalled();
  });

  it('swallows delete failures', () => {
    const next = vi.fn();
    const error = vi.fn();
    service.deleteGame('game-1').subscribe({ next, error });

    http
      .expectOne({ method: 'DELETE', url: `${API}/games/game-1` })
      .flush({}, { status: 500, statusText: 'Server Error' });

    expect(next).not.toHaveBeenCalled();
    expect(error).not.toHaveBeenCalled();
  });

  it('clears the game, HUD and session storage', () => {
    service.state.set(makeState());
    service.hud.set(makeHud());
    sessionStorage.setItem('gameId', 'game-1');
    sessionStorage.setItem('playerName', 'Moaz');

    service.clearGame();

    http
      .expectOne({ method: 'DELETE', url: `${API}/games/game-1` })
      .flush(null, { status: 204, statusText: 'No Content' });

    expect(service.state()).toBeNull();
    expect(service.hud()).toBeNull();
    expect(sessionStorage.getItem('gameId')).toBeNull();
    expect(sessionStorage.getItem('playerName')).toBeNull();
  });

  it('does not call the server when clearing an empty game', () => {
    service.clearGame();
    http.expectNone({ method: 'DELETE', url: `${API}/games/game-1` });
  });

  it('restores a saved game and player name from session storage', () => {
    sessionStorage.setItem('gameId', 'game-1');
    sessionStorage.setItem('playerName', 'Moaz');
    let restored = false;

    service.restoreGame().subscribe((ok) => (restored = ok));

    http.expectOne({ method: 'GET', url: `${API}/games/game-1` }).flush(makeState());
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());

    expect(restored).toBe(true);
    expect(service.state()?.gameId).toBe('game-1');
    expect(service.playerName()).toBe('Moaz');
    expect(service.error()).toBeNull();
  });

  it('returns false when there is no saved game', () => {
    let restored = true;

    service.restoreGame().subscribe((ok) => (restored = ok));

    expect(restored).toBe(false);
    http.expectNone({ method: 'GET', url: `${API}/games/game-1` });
  });

  it('returns false and forgets the id when the saved game no longer exists', () => {
    sessionStorage.setItem('gameId', 'game-1');
    let restored = true;

    service.restoreGame().subscribe((ok) => (restored = ok));
    http
      .expectOne({ method: 'GET', url: `${API}/games/game-1` })
      .flush({ message: 'Game not found.' }, { status: 404, statusText: 'Not Found' });

    expect(restored).toBe(false);
    expect(sessionStorage.getItem('gameId')).toBeNull();
    expect(service.state()).toBeNull();
  });
});
