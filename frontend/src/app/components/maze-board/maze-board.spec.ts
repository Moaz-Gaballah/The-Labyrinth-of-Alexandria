import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAZEBOARD } from './maze-board';

describe('MAZEBOARD', () => {
  let component: MAZEBOARD;
  let fixture: ComponentFixture<MAZEBOARD>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MAZEBOARD]
    })
      .compileComponents();

    fixture = TestBed.createComponent(MAZEBOARD);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
