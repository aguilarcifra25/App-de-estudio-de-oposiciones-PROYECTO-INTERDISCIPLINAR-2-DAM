import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { EstadisticasEvolucionService } from './estadisticas-evolucion';

describe('EstadisticasEvolucionService', () => {
  let service: EstadisticasEvolucionService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(EstadisticasEvolucionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
