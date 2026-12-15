import { TestBed } from '@angular/core/testing';
import { RespuestaUsuario } from './respuesta-usuario';

describe('RespuestaUsuario', () => {
  let service: RespuestaUsuario;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RespuestaUsuario);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
