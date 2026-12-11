import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { LEVELSELECT } from './level-select';
import { GameService } from '../../Services/game-service';
import { MazeSummaryDto } from '../../models/game-model';
import { makeHud, makeMazeSummary, makeState } from '../../testing/fixtures';
import { environment } from '../../../environments/environment';

const API = environment.apiUrl;

const MAZES: MazeSummaryDto[] = [
  makeMazeSummary('catacombs', 'The Catacombs of Kom El-Shoqafa', 15, 13),
  makeMazeSummary('lower-galleries', 'The Lower Galleries', 27, 27),
  makeMazeSummary('burial-chambers', 'The Burial Chambers', 39, 39),
];

describe('LEVELSELECT', () => {
  let fixture: ComponentFixture<LEVELSELECT>;
  let component: LEVELSELECT;
  let game: GameService;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [LEVELSELECT],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    game = TestBed.inject(GameService);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    vi.spyOn(HTMLMediaElement.prototype, 'pause').mockImplementation(() => undefined);
    vi.spyOn(HTMLMediaElement.prototype, 'play').mockResolvedValue(undefined);
    sessionStorage.clear();
  });

  afterEach(() => {
    fixture?.destroy();
    http.verify();
    vi.restoreAllMocks();
  });

  function create() {
    fixture = TestBed.createComponent(LEVELSELECT);
    component = fixture.componentInstance;
    fixture.detectChanges();
    return { fixture, component };
  }

  function loadMazes() {
    http.expectOne(`${API}/mazes`).flush(MAZES);
    fixture.detectChanges();
  }

  it('loads the maze catalogue and remembers the first maze', () => {
    create();
    loadMazes();

    expect(component.mazes()).toEqual(MAZES);
    expect(component.mazeId()).toBe('catacombs');
    expect(component.showMazeModal()).toBe(false);
  });

  it('shows the server error when the catalogue cannot be loaded', () => {
    create();
    http
      .expectOne(`${API}/mazes`)
      .flush({ message: 'Cannot load mazes.' }, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(game.error()).toBe('Cannot load mazes.');
    const error = fixture.nativeElement.querySelector('.error') as HTMLElement;
    expect(error.textContent).toContain('Cannot load mazes.');
  });

  it('opens the maze modal after a level is chosen', () => {
    create();
    http.expectOne(`${API}/mazes`).flush([
      makeMazeSummary('easy-1', 'Easy 1', 15, 13),
      makeMazeSummary('hard-1', 'Hard 1', 27, 27),
      makeMazeSummary('hard-2', 'Hard 2', 39, 39),
    ]);
    fixture.detectChanges();

    component.chooseLevel('HARD');
    fixture.detectChanges();

    expect(component.selectedLevel()).toBe('HARD');
    expect(component.showMazeModal()).toBe(true);
    expect(fixture.nativeElement.querySelector('.modal')).not.toBeNull();
    expect(fixture.nativeElement.querySelectorAll('.maze-card').length).toBe(2);
    expect(fixture.nativeElement.querySelectorAll('.mini-cell').length).toBe(
      27 * 27 + 39 * 39,
    );
  });

  it('shows a loading message in the modal until the catalogue arrives', () => {
    create();

    component.chooseLevel('EASY');
    fixture.detectChanges();
    expect((fixture.nativeElement.querySelector('.empty') as HTMLElement).textContent).toContain(
      'Loading mazes...',
    );

    http.expectOne(`${API}/mazes`).flush([
      makeMazeSummary('easy-1', 'Easy 1', 15, 13),
      makeMazeSummary('easy-2', 'Easy 2', 15, 13),
      makeMazeSummary('hard-1', 'Hard 1', 39, 39),
    ]);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.empty')).toBeNull();
    expect(fixture.nativeElement.querySelectorAll('.maze-card').length).toBe(2);
  });

  it('starts the selected maze at the selected level', () => {
    create();
    loadMazes();
    component.chooseLevel('HARD');

    component.selectMaze('burial-chambers');

    const post = http.expectOne({ method: 'POST', url: `${API}/games` });
    expect(post.request.body).toEqual({
      playerName: 'Adventurer',
      mazeId: 'burial-chambers',
      level: 'HARD',
    });
    post.flush(makeState({ gameId: 'game-9', level: 'HARD' }), {
      status: 201,
      statusText: 'Created',
    });
    http.expectOne(`${API}/games/game-9/hud`).flush(makeHud({ level: 'HARD' }));

    expect(component.mazeId()).toBe('burial-chambers');
    expect(component.showMazeModal()).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/game']);
    expect(game.state()?.gameId).toBe('game-9');
  });

  it('uses the typed player name when starting a game', () => {
    create();
    loadMazes();
    component.onName({ target: { value: '  Moaz  ' } } as unknown as Event);
    component.chooseLevel('MEDIUM');

    component.selectMaze('lower-galleries');

    const post = http.expectOne({ method: 'POST', url: `${API}/games` });
    expect(post.request.body).toEqual({
      playerName: 'Moaz',
      mazeId: 'lower-galleries',
      level: 'MEDIUM',
    });
    post.flush(makeState({ gameId: 'game-10', level: 'MEDIUM' }), {
      status: 201,
      statusText: 'Created',
    });
    http.expectOne(`${API}/games/game-10/hud`).flush(makeHud({ level: 'MEDIUM' }));
  });

  it('falls back to "Adventurer" when the name is blank', () => {
    create();
    loadMazes();
    component.onName({ target: { value: '   ' } } as unknown as Event);
    component.chooseLevel('EASY');

    component.selectMaze('catacombs');

    const post = http.expectOne({ method: 'POST', url: `${API}/games` });
    expect(post.request.body.playerName).toBe('Adventurer');
    post.flush(makeState(), { status: 201, statusText: 'Created' });
    http.expectOne(`${API}/games/game-1/hud`).flush(makeHud());
  });

  it('does not start a game until a maze is selected', () => {
    create();
    loadMazes();

    component.chooseLevel('EASY');
    fixture.detectChanges();

    http.expectNone({ method: 'POST', url: `${API}/games` });
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('closes the modal without starting a game', () => {
    create();
    loadMazes();
    component.chooseLevel('EASY');
    fixture.detectChanges();

    component.closeModal();
    fixture.detectChanges();

    expect(component.showMazeModal()).toBe(false);
    expect(fixture.nativeElement.querySelector('.modal')).toBeNull();
    http.expectNone({ method: 'POST', url: `${API}/games` });
  });

  it('shows an error and stays on the landing page when starting fails', () => {
    create();
    loadMazes();
    component.chooseLevel('HARD');

    component.selectMaze('burial-chambers');
    http
      .expectOne({ method: 'POST', url: `${API}/games` })
      .flush({ message: 'Cannot start a game.' }, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(game.error()).toBe('Cannot start a game.');
    expect(router.navigate).not.toHaveBeenCalled();
    const error = fixture.nativeElement.querySelector('.error') as HTMLElement;
    expect(error.textContent).toContain('Cannot start a game.');
  });

  it('updates the player name from the input event', () => {
    create();
    loadMazes();

    component.onName({ target: { value: 'Alexandria' } } as unknown as Event);

    expect(component.playerName()).toBe('Alexandria');
  });

  it('tracks the hovered level for the gate glow', () => {
    create();
    loadMazes();

    component.onHover('MEDIUM');
    fixture.detectChanges();

    expect(component.hovered()).toBe('MEDIUM');
    expect(fixture.nativeElement.querySelector('.glow.medium').classList).toContain('on');

    component.hovered.set(null);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.glow.medium').classList).not.toContain('on');
  });

  it('toggles the background music', async () => {
    create();
    loadMazes();

    const audio = component.bgm.nativeElement;
    let paused = true;
    Object.defineProperty(audio, 'paused', { configurable: true, get: () => paused });
    vi.spyOn(audio, 'play').mockImplementation(() => {
      paused = false;
      return Promise.resolve();
    });
    vi.spyOn(audio, 'pause').mockImplementation(() => {
      paused = true;
    });

    expect(component.isPlaying()).toBe(false);

    component.toggleMusic();
    await Promise.resolve();
    await Promise.resolve();

    expect(component.isPlaying()).toBe(true);

    component.toggleMusic();
    await fixture.whenStable();

    expect(component.isPlaying()).toBe(false);
    expect(audio.pause).toHaveBeenCalled();
  });
});
