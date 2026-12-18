import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { PreguntasImportar, validarFichero } from './preguntas-importar';
import { errorInterceptor } from '../../../interceptors/error-interceptor';

describe('PreguntasImportar', () => {
  let component: PreguntasImportar;
  let httpMock: HttpTestingController;

  function fichero(nombre: string, contenido = 'enunciado;explicacion;opciones;correctas'): File {
    return new File([contenido], nombre);
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [PreguntasImportar],
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    component = TestBed.createComponent(PreguntasImportar).componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('acepta ficheros csv y json', () => {
    expect(validarFichero(fichero('preguntas.csv'))).toBeNull();
    expect(validarFichero(fichero('preguntas.JSON'))).toBeNull();
  });

  it('rechaza otros formatos y ficheros vacíos sin llamar a la API', () => {
    component.elegir(fichero('preguntas.xlsx'));

    expect(component.fichero()).toBeNull();
    expect(component.errorFichero()).toBe('Solo se admiten ficheros .csv o .json.');

    component.elegir(fichero('vacio.csv', ''));
    expect(component.errorFichero()).toBe('El fichero está vacío.');

    component.importar();
    httpMock.expectNone(() => true);
  });

  it('sube el fichero y muestra las importadas y los rechazos', () => {
    const csv = fichero('preguntas.csv');
    component.elegir(csv);
    component.importar();

    const req = httpMock.expectOne((r) => r.method === 'POST' && r.url.endsWith('/preguntas/importacion'));
    expect(req.request.body instanceof FormData).toBe(true);
    expect((req.request.body as FormData).get('fichero')).toBe(csv);

    req.flush({
      total: 3,
      importadas: 2,
      rechazadas: 1,
      rechazos: [{ fila: 3, enunciado: '¿Sin correcta?', motivo: 'Una pregunta debe tener al menos 1 respuesta correcta' }],
    });

    expect(component.subiendo()).toBe(false);
    expect(component.fichero()).toBeNull();
    expect(component.resultado()?.importadas).toBe(2);
    expect(component.resultado()?.rechazos[0].fila).toBe(3);
  });

  it('muestra el error si la API rechaza el fichero entero', () => {
    component.elegir(fichero('preguntas.json', '{ roto'));
    component.importar();

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/importacion')).flush(
      { title: 'Fichero no válido', status: 400, detail: 'El JSON no tiene un formato válido' },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.resultado()).toBeNull();
    expect(component.errorSubida()).toBe('El JSON no tiene un formato válido');
    expect(component.fichero()?.name).toBe('preguntas.json');
  });

  it('importar otro fichero limpia el resultado', () => {
    component.elegir(fichero('preguntas.csv'));
    component.importar();
    httpMock.expectOne(() => true).flush({ total: 1, importadas: 1, rechazadas: 0, rechazos: [] });

    component.nuevaImportacion();

    expect(component.resultado()).toBeNull();
    expect(component.fichero()).toBeNull();
  });
});