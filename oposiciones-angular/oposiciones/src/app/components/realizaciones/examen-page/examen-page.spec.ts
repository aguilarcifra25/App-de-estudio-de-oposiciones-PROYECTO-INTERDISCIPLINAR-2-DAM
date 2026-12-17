import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ExamenPage } from './examen-page';

describe('ExamenPage', () => {
  let component: ExamenPage;
  let fixture: ComponentFixture<ExamenPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExamenPage],
    }).compileComponents();

    fixture = TestBed.createComponent(ExamenPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
