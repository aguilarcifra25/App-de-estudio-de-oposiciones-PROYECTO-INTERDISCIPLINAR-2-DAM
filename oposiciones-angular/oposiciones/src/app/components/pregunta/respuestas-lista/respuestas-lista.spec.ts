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

  it('no muestra el botón de añadir sin permiso', () => {
    iniciar(1, respuestas);
    httpMock.expectOne((r) => r.url.endsWith('/preguntas/1/respuestas')).flush(
      { title: 'Acceso denegado', status: 403, detail: 'No tienes permiso' },
      { status: 403, statusText: 'Forbidden' },
    );
    fixture.detectChanges();

    expect(component.puedeGestionar()).toBe(false);
    const botones = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    expect(botones.some((b) => b.textContent?.includes('Añadir opción'))).toBe(false);
  });

  it('añade una opción y avisa al detalle', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas.slice(0, 2));
    fixture.detectChanges();

    let emitidas: Respuesta[] | undefined;
    component.respuestasCambiadas.subscribe((lista) => (emitidas = lista));

    component.abrirAnadir();
    component.nuevaForm.setValue({ texto: '  @EmbeddedId  ', correcta: false });
    component.anadir();

    const req = httpMock.expectOne((r) => r.method === 'POST' && r.url.endsWith('/preguntas/1/respuestas'));
    expect(req.request.body).toEqual({ texto: '@EmbeddedId', correcta: false });
    req.flush({ id: 20, texto: '@EmbeddedId', correcta: false, activa: true });

    expect(component.respuestas().length).toBe(3);
    expect(component.anadiendo()).toBe(false);
    expect(emitidas?.length).toBe(3);
    expect(TestBed.inject(NotificacionService).notificaciones()[0].titulo).toBe('Opción añadida');
  });

  it('no envía si el texto está vacío', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.abrirAnadir();
    component.nuevaForm.setValue({ texto: '   ', correcta: true });
    component.anadir();

    httpMock.expectNone((r) => r.method === 'POST');
    expect(component.nuevaForm.controls.texto.hasError('required')).toBe(true);
  });

  it('pinta en el campo el error de validación del servidor', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.abrirAnadir();
    component.nuevaForm.setValue({ texto: 'Algo', correcta: false });
    component.anadir();

    httpMock.expectOne((r) => r.method === 'POST').flush(
      {
        title: 'Datos no válidos',
        status: 400,
        detail: 'Uno o más campos no son válidos',
        errores: [{ campo: 'texto', mensaje: 'El texto de la respuesta es obligatorio' }],
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.nuevaForm.controls.texto.getError('servidor')).toBe('El texto de la respuesta es obligatorio');
    expect(component.anadiendo()).toBe(true);
  });

  it('edita una opción y avisa al detalle', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    let emitidas: Respuesta[] | undefined;
    component.respuestasCambiadas.subscribe((lista) => (emitidas = lista));

    component.abrirEdicion(respuestas[1]);
    component.editForm.setValue({ texto: '  @EmbeddedId  ', correcta: false });
    component.guardarEdicion(respuestas[1]);

    const req = httpMock.expectOne((r) => r.method === 'PUT' && r.url.endsWith('/preguntas/1/respuestas/11'));
    expect(req.request.body).toEqual({ texto: '@EmbeddedId', correcta: false });
    req.flush({ id: 11, texto: '@EmbeddedId', correcta: false, activa: true });

    expect(component.respuestas()[1].texto).toBe('@EmbeddedId');
    expect(component.editandoId()).toBeNull();
    expect(emitidas?.[1].texto).toBe('@EmbeddedId');
  });

  it('no deja desmarcar la única correcta', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.abrirEdicion(respuestas[0]);
    component.editForm.setValue({ texto: '@Id', correcta: false });
    component.guardarEdicion(respuestas[0]);

    httpMock.expectNone((r) => r.method === 'PUT');
    expect(component.errorEdicion()).toContain('única opción correcta');
    expect(component.editandoId()).toBe(10);
  });

  it('muestra el error de regla de negocio del servidor', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush([
      { id: 10, texto: '@Id', correcta: true, activa: true },
      { id: 11, texto: '@Key', correcta: true, activa: true },
    ]);

    const segunda = component.respuestas()[1];
    component.abrirEdicion(segunda);
    component.editForm.setValue({ texto: '@Key', correcta: false });
    component.guardarEdicion(segunda);

    httpMock.expectOne((r) => r.method === 'PUT').flush(
      {
        title: 'Regla de negocio incumplida',
        status: 400,
        detail: 'No se puede desmarcar la única respuesta correcta de la pregunta',
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.errorEdicion()).toBe('No se puede desmarcar la única respuesta correcta de la pregunta');
  });

  it('cancelar la edición no envía nada', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.abrirEdicion(respuestas[1]);
    component.editForm.setValue({ texto: 'Otro texto', correcta: false });
    component.cancelarEdicion();

    httpMock.expectNone((r) => r.method === 'PUT');
    expect(component.editandoId()).toBeNull();
    expect(component.respuestas()[1].texto).toBe('@Key');
  });

  it('quita una opción tras confirmar y avisa al detalle', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    let emitidas: Respuesta[] | undefined;
    component.respuestasCambiadas.subscribe((lista) => (emitidas = lista));

    component.pedirConfirmacionBorrado(respuestas[2]);
    expect(component.confirmandoBorradoId()).toBe(12);
    component.confirmarBorrado(respuestas[2]);

    httpMock.expectOne((r) => r.method === 'DELETE' && r.url.endsWith('/preguntas/1/respuestas/12')).flush(null);

    expect(component.respuestas().map((r) => r.id)).toEqual([10, 11]);
    expect(component.confirmandoBorradoId()).toBeNull();
    expect(emitidas?.length).toBe(2);
    expect(TestBed.inject(NotificacionService).notificaciones()[0].titulo).toBe('Opción quitada');
  });

  it('no deja quitar si solo quedan 2 opciones', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas.slice(0, 2));

    expect(component.motivoNoBorrable(respuestas[1])).toBe('La pregunta debe conservar al menos 2 opciones.');

    component.pedirConfirmacionBorrado(respuestas[1]);
    component.confirmarBorrado(respuestas[1]);

    httpMock.expectNone((r) => r.method === 'DELETE');
    expect(component.errorBorrado()).toBe('La pregunta debe conservar al menos 2 opciones.');
  });

  it('no deja quitar la única correcta', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    expect(component.motivoNoBorrable(respuestas[0])).toBe('Es la única opción correcta de la pregunta.');
    expect(component.motivoNoBorrable(respuestas[1])).toBeNull();
  });

  it('muestra el error del servidor al quitar', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.pedirConfirmacionBorrado(respuestas[1]);
    component.confirmarBorrado(respuestas[1]);

    httpMock.expectOne((r) => r.method === 'DELETE').flush(
      {
        title: 'Regla de negocio incumplida',
        status: 400,
        detail: 'No se puede borrar: la pregunta debe conservar al menos 2 respuestas',
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.errorBorrado()).toBe('No se puede borrar: la pregunta debe conservar al menos 2 respuestas');
    expect(component.respuestas().length).toBe(3);
  });

  it('cancelar el borrado no envía nada', () => {
    iniciar(1);
    httpMock.expectOne((r) => r.method === 'GET').flush(respuestas);

    component.pedirConfirmacionBorrado(respuestas[2]);
    component.cancelarBorrado();

    httpMock.expectNone((r) => r.method === 'DELETE');
    expect(component.confirmandoBorradoId()).toBeNull();
  });
});