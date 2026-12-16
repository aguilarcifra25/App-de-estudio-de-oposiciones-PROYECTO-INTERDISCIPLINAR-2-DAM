import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { PreguntaEditar } from './pregunta-editar';
import { errorInterceptor } from '../../../interceptors/error-interceptor';

const preguntaApi = {
  id: 1,
  enunciado: 'Enunciado original',
  explicacion: 'Explicación original',
  activa: true,
  fechaCreacion: '2026-12-16T09:00:00Z',
  creadorNombre: 'Administrador',
  respuestas: [
    { id: 10, texto: '@Id', correcta: true, activa: true },
    { id: 11, texto: '@Key', correcta: false, activa: true },
  ],
};

describe('PreguntaEditar', () => {
  let httpMock: HttpTestingController;

  function crear(id: string): PreguntaEditar {
    TestBed.configureTestingModule({
      imports: [PreguntaEditar],
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id }) } } },
      ],
    });
    const component = TestBed.createComponent(PreguntaEditar).componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    return component;
  }

  it('rellena el formulario con la pregunta actual', () => {
    const component = crear('1');
    httpMock.expectOne((r) => r.method === 'GET' && r.url.endsWith('/preguntas/1')).flush(preguntaApi);

    expect(component.form.controls.enunciado.value).toBe('Enunciado original');
    expect(component.form.controls.explicacion.value).toBe('Explicación original');
  });

  it('no envía si el enunciado está vacío', () => {
    const component = crear('1');
    httpMock.expectOne((r) => r.method === 'GET').flush(preguntaApi);

    component.form.controls.enunciado.setValue('   ');
    component.form.controls.enunciado.setValue('');
    component.guardar();

    httpMock.expectNone((r) => r.method === 'PUT');
    expect(component.form.controls.enunciado.hasError('required')).toBe(true);
  });

  it('envía el PUT y vuelve al detalle', () => {
    const component = crear('1');
    const router = TestBed.inject(Router);
    const navegar = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    httpMock.expectOne((r) => r.method === 'GET').flush(preguntaApi);

    component.form.controls.enunciado.setValue('  Enunciado nuevo  ');
    component.form.controls.explicacion.setValue('   ');
    component.guardar();

    const req = httpMock.expectOne((r) => r.method === 'PUT' && r.url.endsWith('/preguntas/1'));
    expect(req.request.body).toEqual({ enunciado: 'Enunciado nuevo', explicacion: null });
    req.flush({ ...preguntaApi, enunciado: 'Enunciado nuevo', explicacion: null });

    expect(navegar).toHaveBeenCalledWith(['/preguntas', 1]);
  });

  it('pinta el error del servidor en el campo', () => {
    const component = crear('1');
    httpMock.expectOne((r) => r.method === 'GET').flush(preguntaApi);

    component.form.controls.enunciado.setValue('Otro enunciado');
    component.guardar();

    httpMock.expectOne((r) => r.method === 'PUT').flush(
      {
        title: 'Datos no válidos',
        status: 400,
        detail: 'Uno o más campos no son válidos',
        errores: [{ campo: 'enunciado', mensaje: 'El enunciado es obligatorio' }],
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.form.controls.enunciado.getError('servidor')).toBe('El enunciado es obligatorio');
  });

  it('muestra el error si la pregunta no existe', () => {
    const component = crear('999');
    httpMock.expectOne((r) => r.url.endsWith('/preguntas/999')).flush(
      { title: 'Recurso no encontrado', status: 404, detail: 'No existe la pregunta con id 999' },
      { status: 404, statusText: 'Not Found' },
    );

    expect(component.errorCarga()).toBe('No existe la pregunta con id 999');
  });
});