import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { PreguntaForm } from './pregunta-form';

describe('PreguntaForm', () => {
  let component: PreguntaForm;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [PreguntaForm],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    component = TestBed.createComponent(PreguntaForm).componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  it('empieza con 2 respuestas y no permite bajar de 2', () => {
    expect(component.respuestas.length).toBe(2);
    component.quitarRespuesta(0);
    expect(component.respuestas.length).toBe(2);
  });

  it('es inválido si ninguna respuesta es correcta', () => {
    component.form.controls.enunciado.setValue('¿Pregunta?');
    component.respuestas.at(0).patchValue({ texto: 'A', correcta: false });
    component.respuestas.at(1).patchValue({ texto: 'B', correcta: false });

    expect(component.respuestas.hasError('sinCorrecta')).toBe(true);
    expect(component.form.invalid).toBe(true);
  });

  it('no envía nada si el formulario es inválido', () => {
    component.guardar();
    httpMock.expectNone(() => true);
  });

  it('envía la pregunta cuando es válida', () => {
    component.form.controls.enunciado.setValue('¿Pregunta?');
    component.respuestas.at(0).patchValue({ texto: 'A', correcta: true });
    component.respuestas.at(1).patchValue({ texto: 'B', correcta: false });

    component.guardar();

    const req = httpMock.expectOne((r) => r.method === 'POST' && r.url.endsWith('/preguntas'));
    expect(req.request.body.respuestas.length).toBe(2);
  });
});