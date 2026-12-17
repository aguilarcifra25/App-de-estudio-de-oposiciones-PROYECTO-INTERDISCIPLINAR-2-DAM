import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { PreguntaDetalle } from './pregunta-detalle';
import { errorInterceptor } from '../../../interceptors/error-interceptor';

describe('PreguntaDetalle', () => {
  let httpMock: HttpTestingController;

  function crear(id: string): PreguntaDetalle {
    TestBed.configureTestingModule({
      imports: [PreguntaDetalle],
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id }) } } },
      ],
    });
    const component = TestBed.createComponent(PreguntaDetalle).componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    return component;
  }

  it('muestra la pregunta con sus respuestas', () => {
    const component = crear('1');

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/1')).flush({
      id: 1,
      enunciado: '¿Clave primaria?',
      activa: true,
      fechaCreacion: '2026-12-16T09:00:00Z',
      creadorNombre: 'Administrador',
      respuestas: [
        { id: 10, texto: '@Id', correcta: true, activa: true },
        { id: 11, texto: '@Key', correcta: false, activa: true },
      ],
    });

    expect(component.pregunta()?.id).toBe(1);
    expect(component.respuestas().length).toBe(2);
    expect(component.numCorrectas()).toBe(1);
  });

  it('muestra el error si el id no existe', () => {
    const component = crear('999');

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/999')).flush(
      { title: 'Recurso no encontrado', status: 404, detail: 'No existe la pregunta con id 999' },
      { status: 404, statusText: 'Not Found' },
    );

    expect(component.pregunta()).toBeNull();
    expect(component.error()).toBe('No existe la pregunta con id 999');
  });

  it('no llama a la API si el id no es válido', () => {
    const component = crear('abc');

    httpMock.expectNone(() => true);
    expect(component.error()).toBe('El identificador de la pregunta no es válido.');
  });
});