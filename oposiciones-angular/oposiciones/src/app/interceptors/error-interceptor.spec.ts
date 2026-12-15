import { TestBed } from '@angular/core/testing';
import { HttpClient, HttpContext, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { errorInterceptor, SIN_AVISO_ERROR } from './error-interceptor';
import { NotificacionService } from '../services/notificacion';
import { ApiError } from '../interfaces/problem-detail';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let notificaciones: NotificacionService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    notificaciones = TestBed.inject(NotificacionService);
  });

  afterEach(() => httpMock.verify());

  it('convierte un Problem Details en ApiError y muestra un aviso', () => {
    let recibido: ApiError | undefined;
    http.get('/preguntas/99').subscribe({ error: (e) => (recibido = e) });

    httpMock.expectOne('/preguntas/99').flush(
      { title: 'Recurso no encontrado', status: 404, detail: 'No existe la pregunta con id 99' },
      { status: 404, statusText: 'Not Found' },
    );

    expect(recibido?.status).toBe(404);
    expect(recibido?.mensaje).toBe('No existe la pregunta con id 99');
    expect(notificaciones.notificaciones().length).toBe(1);
    expect(notificaciones.notificaciones()[0].titulo).toBe('Recurso no encontrado');
  });

  it('pasa los errores de validación por campo', () => {
    let recibido: ApiError | undefined;
    http.post('/preguntas', {}).subscribe({ error: (e) => (recibido = e) });

    httpMock.expectOne('/preguntas').flush(
      {
        title: 'Datos no válidos',
        status: 400,
        detail: 'Uno o más campos no son válidos',
        errores: [{ campo: 'enunciado', mensaje: 'El enunciado es obligatorio' }],
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(recibido?.errores).toEqual([{ campo: 'enunciado', mensaje: 'El enunciado es obligatorio' }]);
  });

  it('usa un mensaje por defecto si la respuesta no es Problem Details', () => {
    let recibido: ApiError | undefined;
    http.get('/preguntas').subscribe({ error: (e) => (recibido = e) });

    httpMock.expectOne('/preguntas').flush(null, { status: 500, statusText: 'Server Error' });

    expect(recibido?.titulo).toBe('Error del servidor');
  });

  it('no muestra aviso si la petición lleva SIN_AVISO_ERROR', () => {
    http
      .get('/preguntas', { context: new HttpContext().set(SIN_AVISO_ERROR, true) })
      .subscribe({ error: () => {} });

    httpMock.expectOne('/preguntas').flush(null, { status: 403, statusText: 'Forbidden' });

    expect(notificaciones.notificaciones().length).toBe(0);
  });
});