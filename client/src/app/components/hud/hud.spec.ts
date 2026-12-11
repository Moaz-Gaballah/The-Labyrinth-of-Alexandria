import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { HUD } from './hud';
import { GameService } from '../../Services/game-service';
import { makeHud, makeState } from '../../testing/fixtures';

describe('HUD', () => {
  let fixture: ComponentFixture<HUD>;
  let component: HUD;
  let game: GameService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HUD],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    game = TestBed.inject(GameService);
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  function create() {
    fixture = TestBed.createComponent(HUD);
    component = fixture.componentInstance;
    fixture.detectChanges();
    return { fixture, component };
  }

  function setGame(stateOverrides = {}, hudOverrides = {}) {
    game.state.set(makeState(stateOverrides));
    game.hud.set(makeHud(hudOverrides));
    fixture.detectChanges();
  }

  it('renders nothing until both the state and HUD are available', () => {
    create();
    expect(fixture.nativeElement.querySelector('.hud')).toBeNull();
    expect(component.view()).toBeNull();
  });

  it('does not render with only the state', () => {
    create();
    game.state.set(makeState());
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.hud')).toBeNull();
  });

  it('renders lives, position, turn, gems and level', () => {
    create();
    setGame(
      { lives: 2, maxLives: 5, level: 'MEDIUM' },
      {
        lives: 2,
        position: { x: 4, y: 7 },
        turn: 12,
        gemsCollected: 3,
        bearingDegrees: 90,
        level: 'MEDIUM',
      },
    );

    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain('2 / 5');
    expect(text).toContain('(x: 4, y: 7)');
    expect(text).toContain('12');
    expect(text).toContain('Gems collected: 3');
    expect(text).toContain('Level: Medium');
    expect(fixture.nativeElement.querySelectorAll('.heart').length).toBe(5);
    expect(fixture.nativeElement.querySelectorAll('img.heart[src="/HUD/filled-heart.svg"]').length).toBe(2);
    expect(fixture.nativeElement.querySelectorAll('img.heart[src="/HUD/empty-heart.svg"]').length).toBe(3);
  });

  it('shows the direction label and bearing text for the main compass points', () => {
    create();
    const cases: Array<[number, string]> = [
      [0, 'N'],
      [45, 'NE'],
      [90, 'E'],
      [135, 'SE'],
      [180, 'S'],
      [225, 'SW'],
      [270, 'W'],
      [315, 'NW'],
      [359, 'N'],
    ];

    for (const [bearing, label] of cases) {
      setGame({}, { bearingDegrees: bearing });
      expect(component.directionLabel).toBe(label);
      expect(component.bearingText).toBe(String(Math.round(bearing)).padStart(3, '0') + '°');
    }
  });

  it('exposes computed HUD helpers', () => {
    create();
    setGame({ maxLives: 5 }, { lives: 2, bearingDegrees: 45, level: 'HARD' });

    expect(component.view()).toMatchObject({ lives: 2, maxLives: 5, status: 'IN_PROGRESS' });
    expect(component.heartLives).toEqual([true, true, false, false, false]);
    expect(component.bearingText).toBe('045°');
    expect(component.levelText).toBe('Hard');
  });

  it('shows the victory banner only for WON', () => {
    create();
    setGame({ status: 'WON' });

    const banner = fixture.nativeElement.querySelector('.banner');
    expect(banner).not.toBeNull();
    expect(banner.classList).toContain('won');
    expect(banner.textContent).toContain('WON');
    expect(fixture.nativeElement.querySelector('.hud')).not.toBeNull();
  });

  it('shows the defeat banner only for LOST', () => {
    create();
    setGame({ status: 'LOST' });

    const banner = fixture.nativeElement.querySelector('.banner');
    expect(banner.classList).toContain('lost');
    expect(banner.textContent).toContain('LOST');
  });

  it('does not show a banner while playing', () => {
    create();
    setGame({ status: 'IN_PROGRESS' });
    expect(fixture.nativeElement.querySelector('.banner')).toBeNull();
  });

  it('flashes the lives block when a LifeLost event arrives and clears it after 600ms', () => {
    vi.useFakeTimers();
    create();
    setGame();

    game.events$.next({ type: 'LifeLost', payload: { cause: 'WELL' } });
    fixture.detectChanges();

    expect(component.flash()).toBe('life');
    expect(fixture.nativeElement.querySelector('.lives-block').classList).toContain('flash-life');

    vi.advanceTimersByTime(600);
    fixture.detectChanges();

    expect(component.flash()).toBeNull();
    expect(fixture.nativeElement.querySelector('.lives-block').classList).not.toContain('flash-life');
  });

  it('flashes the gems block when a GemCollected event arrives and clears it after 600ms', () => {
    vi.useFakeTimers();
    create();
    setGame();

    game.events$.next({ type: 'GemCollected', payload: {} });
    fixture.detectChanges();

    expect(component.flash()).toBe('gem');
    expect(fixture.nativeElement.querySelector('.gems').classList).toContain('flash-gem');

    vi.advanceTimersByTime(600);
    fixture.detectChanges();

    expect(component.flash()).toBeNull();
    expect(fixture.nativeElement.querySelector('.gems').classList).not.toContain('flash-gem');
  });

  it('flashes the stats block when a TeleportedThroughLoophole event arrives and clears it after 600ms', () => {
    vi.useFakeTimers();
    create();
    setGame();

    game.events$.next({ type: 'TeleportedThroughLoophole', payload: {} });
    fixture.detectChanges();

    expect(component.flash()).toBe('teleport');
    expect(fixture.nativeElement.querySelector('.stats').classList).toContain('flash-teleport');

    vi.advanceTimersByTime(600);
    fixture.detectChanges();

    expect(component.flash()).toBeNull();
    expect(fixture.nativeElement.querySelector('.stats').classList).not.toContain('flash-teleport');
  });

  it('ignores events that do not have a HUD animation', () => {
    create();
    setGame();

    game.events$.next({ type: 'HeroMoved', payload: {} });
    game.events$.next({ type: 'GameEnded', payload: { won: true } });
    fixture.detectChanges();

    expect(component.flash()).toBeNull();
  });

  it('replaces the current flash when another event arrives', () => {
    vi.useFakeTimers();
    create();
    setGame();

    game.events$.next({ type: 'GemCollected', payload: {} });
    fixture.detectChanges();
    expect(component.flash()).toBe('gem');

    game.events$.next({ type: 'LifeLost', payload: {} });
    fixture.detectChanges();
    expect(component.flash()).toBe('life');
    expect(fixture.nativeElement.querySelector('.gems').classList).not.toContain('flash-gem');
    expect(fixture.nativeElement.querySelector('.lives-block').classList).toContain('flash-life');
  });
});
