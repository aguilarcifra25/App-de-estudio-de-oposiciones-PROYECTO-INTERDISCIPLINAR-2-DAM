import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HistorialDetallePage } from './historial-detalle-page';

describe('HistorialDetallePage', () => {
  let component: HistorialDetallePage;
  let fixture: ComponentFixture<HistorialDetallePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HistorialDetallePage],
    }).compileComponents();

    fixture = TestBed.createComponent(HistorialDetallePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
