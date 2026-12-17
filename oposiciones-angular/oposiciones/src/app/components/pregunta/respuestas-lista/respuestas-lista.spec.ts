import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { RespuestasLista } from './respuestas-lista';
import { errorInterceptor } from '../../../interceptors/error-interceptor';
import { NotificacionService } from '../../../services/notificacion';
import { Respuesta } from '../../../interfaces/pregunta';

const respuestas: Respuesta[] = [
  { id: 10, texto: '@Id', correcta: true, activa: true },
  { id: 11, texto: '@Key', correcta: false, activa: true },
  { id: 12, texto: '@PrimaryKey', correcta: false, activa: false },
];

describe('RespuestasLista', () => {
  let fixture: ComponentFixture<RespuestasLista>;
  let component: RespuestasLista;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RespuestasLista],
      providers: [provideHttpClient(withInterceptors([errorInterceptor])), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(RespuestasLista);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  function iniciar(id: number, respaldo: Respuesta[] = []): void {
    fixture.componentRef.setInput('preguntaId', id);
    fixture.componentRef.setInput('respaldo', respaldo);
    fixture.detectChanges();
  }

  it('pide las opciones de la pregunta y las muestra', () => {
    iniciar(1);

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/1/respuestas')).flush(respuestas);
    fixture.detectChanges();

    expect(component.estado()).toBe('listo');
    expect(component.respuestas().length).toBe(3);
    expect(component.numCorrectas()).toBe(1);
    expect(component.numInactivas()).toBe(1);
    expect(fixture.nativeElement.querySelectorAll('li.opcion').length).toBe(3);
  });

  it('con 403 muestra el respaldo y un aviso, sin notificación de error', () => {
    iniciar(1, respuestas.slice(0, 2));

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/1/respuestas')).flush(
      { title: 'Acceso denegado', status: 403, detail: 'No tienes permiso para realizar esta operación' },
      { status: 403, statusText: 'Forbidden' },
    );
    fixture.detectChanges();

    expect(component.estado()).toBe('sin-permiso');
    expect(component.respuestas().length).toBe(2);
    expect(fixture.nativeElement.querySelector('.alert-warning')).not.toBeNull();
    expect(TestBed.inject(NotificacionService).notificaciones().length).toBe(0);
  });

  it('con 404 muestra el error y permite reintentar', () => {
    iniciar(999);

    httpMock.expectOne((r) => r.url.endsWith('/preguntas/999/respuestas')).flush(
      { title: 'Recurso no encontrado', status: 404, detail: 'No existe la pregunta con id 999' },
      { status: 404, statusText: 'Not Found' },
    );
    fixture.detectChanges();

    expect(component.estado()).toBe('error');
    expect(component.mensajeError()).toBe('No existe la pregunta con id 999');

    component.recargar();
    httpMock.expectOne((r) => r.url.endsWith('/preguntas/999/respuestas'));
  });
});