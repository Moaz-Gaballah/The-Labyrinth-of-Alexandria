import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HUD } from './hud';

describe('HUD', () => {
  let component: HUD;
  let fixture: ComponentFixture<HUD>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HUD]
    })
      .compileComponents();

    fixture = TestBed.createComponent(HUD);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
