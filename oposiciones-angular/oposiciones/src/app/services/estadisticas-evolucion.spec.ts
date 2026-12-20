import { TestBed } from '@angular/core/testing';
import { EstadisticasEvolucion } from './estadisticas-evolucion';

describe('EstadisticasEvolucion', () => {
  let service: EstadisticasEvolucion;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EstadisticasEvolucion);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
