import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { RespuestaUsuarioService } from './respuesta-usuario';

describe('RespuestaUsuarioService', () => {
  let service: RespuestaUsuarioService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(RespuestaUsuarioService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});