import { TestBed } from '@angular/core/testing';
import { Repaso } from './repaso';

describe('Repaso', () => {
  let service: Repaso;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Repaso);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
