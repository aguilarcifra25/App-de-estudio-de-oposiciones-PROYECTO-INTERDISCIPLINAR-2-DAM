import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EvolucionNotas } from './evolucion-notas';

describe('EvolucionNotas', () => {
  let component: EvolucionNotas;
  let fixture: ComponentFixture<EvolucionNotas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EvolucionNotas],
    }).compileComponents();

    fixture = TestBed.createComponent(EvolucionNotas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
