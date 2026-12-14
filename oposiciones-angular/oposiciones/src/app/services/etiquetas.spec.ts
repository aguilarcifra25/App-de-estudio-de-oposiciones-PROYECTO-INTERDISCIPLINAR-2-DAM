import { TestBed } from '@angular/core/testing';
import { Etiquetas } from './etiquetas';

describe('Etiquetas', () => {
  let service: Etiquetas;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Etiquetas);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
