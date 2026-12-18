import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PreguntasFalladasChart } from './preguntas-falladas-chart';
import { errorInterceptor } from '../../../interceptors/error-interceptor';

describe('PreguntasFalladasChart', () => {
  let httpMock: HttpTestingController;

  function crear(): { component: PreguntasFalladasChart; html: () => string } {
    TestBed.configureTestingModule({
      imports: [PreguntasFalladasChart],
      providers: [provideHttpClient(withInterceptors([errorInterceptor])), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(PreguntasFalladasChart);
    httpMock = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    return {
      component: fixture.componentInstance,
      html: () => {
        fixture.detectChanges();
        return (fixture.nativeElement as HTMLElement).textContent ?? '';
      },
    };
  }

  afterEach(() => httpMock.verify());

  it('con fallos pinta una barra por pregunta con su porcentaje', () => {
    const { component, html } = crear();

    const req = httpMock.expectOne((r) => r.url.endsWith('/estadisticas/falladas'));
    expect(req.request.params.get('limite')).toBe('5');
    req.flush([
      { preguntaId: 3, enunciado: '¿Qué hace orphanRemoval?', intentos: 4, fallos: 3, porcentajeFallo: 75 },
      { preguntaId: 1, enunciado: '¿Qué es @Id?', intentos: 2, fallos: 1, porcentajeFallo: 50 },
    ]);

    expect(component.datos().length).toBe(2);
    expect(component.nivel(75)).toBe('alto');
    expect(component.nivel(50)).toBe('medio');
    expect(html()).toContain('¿Qué hace orphanRemoval?');
    expect(html()).toContain('3/4');
    expect(html()).not.toContain('No tienes preguntas falladas');
  });

  it('sin fallos muestra el mensaje vacío', () => {
    const { component, html } = crear();

    httpMock.expectOne((r) => r.url.endsWith('/estadisticas/falladas')).flush([]);

    expect(component.datos()).toEqual([]);
    expect(html()).toContain('No tienes preguntas falladas');
  });

  it('si la API falla muestra el error y permite reintentar', () => {
    const { component, html } = crear();

    httpMock.expectOne((r) => r.url.endsWith('/estadisticas/falladas')).flush(
      { title: 'No autenticado', status: 401, detail: 'Debes iniciar sesión para acceder a este recurso' },
      { status: 401, statusText: 'Unauthorized' },
    );

    expect(component.error()).toBe('Debes iniciar sesión para acceder a este recurso');
    expect(html()).toContain('Reintentar');

    component.cargarDatos();
    httpMock.expectOne((r) => r.url.endsWith('/estadisticas/falladas')).flush([]);
    expect(component.error()).toBeNull();
  });

  it('la barra nunca pasa del 100 %', () => {
    const { component } = crear();
    httpMock.expectOne(() => true).flush([]);

    expect(component.anchoBarra(150)).toBe(100);
    expect(component.anchoBarra(-5)).toBe(0);
  });
});