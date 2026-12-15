import { TestBed } from '@angular/core/testing';
import { Realizacion } from './realizacion';

describe('Realizacion', () => {
  let service: Realizacion;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Realizacion);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
