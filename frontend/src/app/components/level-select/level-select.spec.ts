import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LEVELSELECT } from './level-select';

describe('LEVELSELECT', () => {
  let component: LEVELSELECT;
  let fixture: ComponentFixture<LEVELSELECT>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LEVELSELECT]
    })
      .compileComponents();

    fixture = TestBed.createComponent(LEVELSELECT);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
