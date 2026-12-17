import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { PreguntasPage } from './preguntas-page';
import { PageResponse } from '../../../interfaces/page-response';
import { PreguntaResumen } from '../../../interfaces/pregunta';

function pagina(content: PreguntaResumen[], page = 0, totalPages = 1, totalElements = content.length): PageResponse<PreguntaResumen> {
  return { content, page, size: 10, totalElements, totalPages };
}

const pregunta: PreguntaResumen = {
  id: 1,
  enunciado: '¿Qué anotación marca la clave primaria?',
  activa: true,
  fechaCreacion: '2026-12-16T09:00:00Z',
  creadorNombre: 'Administrador',
  numRespuestas: 4,
};

describe('PreguntasPage', () => {
  let component: PreguntasPage;
  let httpMock: HttpTestingController;

  function listado(): TestRequest[] {
    return httpMock.match((r) => r.url.endsWith('/preguntas') && r.params.get('size') === '10');
  }

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({
      imports: [PreguntasPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    component = TestBed.createComponent(PreguntasPage).componentInstance;
    httpMock = TestBed.inject(HttpTestingController);

    httpMock.match((r) => r.params.get('size') === '1').forEach((r) => r.flush(pagina([], 0, 0, 0)));
  });

  afterEach(() => vi.useRealTimers());

  it('carga la primera página al entrar', () => {
    const [req] = listado();
    expect(req.request.params.get('page')).toBe('0');
    req.flush(pagina([pregunta], 0, 3, 25));

    expect(component.preguntas().length).toBe(1);
    expect(component.totalPaginas()).toBe(3);
    expect(component.totalResultados()).toBe(25);
  });

  it('pide la página indicada al paginar', () => {
    listado()[0].flush(pagina([pregunta], 0, 3, 25));

    component.cambiarPagina(2);

    const [req] = listado();
    expect(req.request.params.get('page')).toBe('2');
  });

  it('filtra por estado y vuelve a la primera página', () => {
    listado()[0].flush(pagina([pregunta], 0, 3, 25));
    component.cambiarPagina(2);
    listado()[0].flush(pagina([pregunta], 2, 3, 25));

    component.cambiarEstado('inactivas');

    const [req] = listado();
    expect(req.request.params.get('activa')).toBe('false');
    expect(req.request.params.get('page')).toBe('0');
  });

  it('filtra por texto tras escribir', () => {
    listado()[0].flush(pagina([pregunta]));

    component.actualizarBusqueda('clave');
    vi.advanceTimersByTime(300);

    const [req] = listado();
    expect(req.request.params.get('texto')).toBe('clave');
  });
});