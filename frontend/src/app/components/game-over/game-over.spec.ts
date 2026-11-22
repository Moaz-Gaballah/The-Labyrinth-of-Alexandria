import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GAMEOVER } from './game-over';

describe('GAMEOVER', () => {
  let component: GAMEOVER;
  let fixture: ComponentFixture<GAMEOVER>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GAMEOVER]
    })
      .compileComponents();

    fixture = TestBed.createComponent(GAMEOVER);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
