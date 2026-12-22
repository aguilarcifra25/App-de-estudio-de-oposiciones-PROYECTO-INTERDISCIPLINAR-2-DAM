import { Component, computed, effect, inject, input, output, signal, untracked } from '@angular/core';
import { HttpContext } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Respuesta, RespuestaRequest } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { NotificacionService } from '../../../services/notificacion';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';

type Estado = 'cargando' | 'listo' | 'sin-permiso' | 'error';

@Component({
  selector: 'app-respuestas-lista',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './respuestas-lista.html',
  styleUrl: './respuestas-lista.css',
})
export class RespuestasLista {
  private readonly preguntaService = inject(PreguntaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly fb = inject(FormBuilder).nonNullable;

  readonly preguntaId = input.required<number>();
  readonly respaldo = input<Respuesta[]>([]);
  readonly respuestasCambiadas = output<Respuesta[]>();

  readonly estado = signal<Estado>('cargando');
  readonly desdeApi = signal<Respuesta[]>([]);
  readonly mensajeError = signal<string | null>(null);

  readonly anadiendo = signal(false);
  readonly guardando = signal(false);
  readonly errorAnadir = signal<string | null>(null);

  readonly nuevaForm = this.fb.group({
    texto: ['', [Validators.required, Validators.maxLength(500)]],
    correcta: [false],
  });

  readonly editandoId = signal<number | null>(null);
  readonly guardandoEdicion = signal(false);
  readonly errorEdicion = signal<string | null>(null);

  readonly editForm = this.fb.group({
    texto: ['', [Validators.required, Validators.maxLength(500)]],
    correcta: [false],
  });

  readonly confirmandoBorradoId = signal<number | null>(null);
  readonly borrando = signal(false);
  readonly errorBorrado = signal<string | null>(null);

  readonly respuestas = computed(() =>
    this.estado() === 'sin-permiso' ? this.respaldo() : this.desdeApi(),
  );
  readonly numCorrectas = computed(() => this.respuestas().filter((r) => r.correcta).length);
  readonly numInactivas = computed(() => this.respuestas().filter((r) => !r.activa).length);
  readonly puedeGestionar = computed(() => this.estado() === 'listo');

  constructor() {
    effect(() => {
      const id = this.preguntaId();
      untracked(() => this.cargar(id));
    });
  }

  recargar(): void {
    this.cargar(this.preguntaId());
  }

  letra(indice: number): string {
    return String.fromCharCode(65 + indice);
  }

  abrirAnadir(): void {
    this.cancelarEdicion();
    this.cancelarBorrado();
    this.nuevaForm.reset({ texto: '', correcta: false });
    this.errorAnadir.set(null);
    this.anadiendo.set(true);
  }

  cancelarAnadir(): void {
    this.anadiendo.set(false);
    this.errorAnadir.set(null);
  }

  textoInvalido(): boolean {
    const control = this.nuevaForm.controls.texto;
    return control.invalid && (control.touched || control.dirty);
  }

  anadir(): void {
    this.errorAnadir.set(null);

    const texto = this.nuevaForm.controls.texto.value.trim();
    if (!texto) {
      this.nuevaForm.controls.texto.setValue('');
    }
    if (this.nuevaForm.invalid) {
      this.nuevaForm.markAllAsTouched();
      return;
    }

    const payload: RespuestaRequest = {
      texto,
      correcta: this.nuevaForm.controls.correcta.value,
    };

    this.guardando.set(true);

    this.preguntaService
      .createRespuesta(this.preguntaId(), payload, new HttpContext().set(SIN_AVISO_ERROR, true))
      .subscribe({
        next: (creada) => {
          const lista = [...this.desdeApi(), creada];
          this.desdeApi.set(lista);
          this.respuestasCambiadas.emit(lista);
          this.guardando.set(false);
          this.anadiendo.set(false);
          this.notificaciones.exito('Opción añadida', 'La opción se ha añadido a la pregunta.');
        },
        error: (err: ApiError) => {
          this.guardando.set(false);
          const errorTexto = err.errores.find((e) => e.campo === 'texto');
          if (errorTexto) {
            this.nuevaForm.controls.texto.setErrors({ servidor: errorTexto.mensaje });
            this.nuevaForm.controls.texto.markAsTouched();
          } else {
            this.errorAnadir.set(err.mensaje);
          }
        },
      });
  }

  abrirEdicion(respuesta: Respuesta): void {
    this.anadiendo.set(false);
    this.cancelarBorrado();
    this.errorEdicion.set(null);
    this.editForm.reset({ texto: respuesta.texto, correcta: respuesta.correcta });
    this.editandoId.set(respuesta.id);
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.errorEdicion.set(null);
  }

  textoEdicionInvalido(): boolean {
    const control = this.editForm.controls.texto;
    return control.invalid && (control.touched || control.dirty);
  }

  esUnicaCorrecta(respuesta: Respuesta): boolean {
    return respuesta.correcta && this.numCorrectas() === 1;
  }

  guardarEdicion(respuesta: Respuesta): void {
    this.errorEdicion.set(null);

    const texto = this.editForm.controls.texto.value.trim();
    if (!texto) {
      this.editForm.controls.texto.setValue('');
    }
    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }

    const correcta = this.editForm.controls.correcta.value;
    if (this.esUnicaCorrecta(respuesta) && !correcta) {
      this.errorEdicion.set('Es la única opción correcta: marca otra como correcta antes de desmarcar esta.');
      return;
    }

    if (texto === respuesta.texto && correcta === respuesta.correcta) {
      this.cancelarEdicion();
      return;
    }

    this.guardandoEdicion.set(true);

    this.preguntaService
      .updateRespuesta(this.preguntaId(), respuesta.id, { texto, correcta }, new HttpContext().set(SIN_AVISO_ERROR, true))
      .subscribe({
        next: (actualizada) => {
          const lista = this.desdeApi().map((r) => (r.id === actualizada.id ? actualizada : r));
          this.desdeApi.set(lista);
          this.respuestasCambiadas.emit(lista);
          this.guardandoEdicion.set(false);
          this.editandoId.set(null);
          this.notificaciones.exito('Opción actualizada', 'Los cambios de la opción se han guardado.');
        },
        error: (err: ApiError) => {
          this.guardandoEdicion.set(false);
          const errorTexto = err.errores.find((e) => e.campo === 'texto');
          if (errorTexto) {
            this.editForm.controls.texto.setErrors({ servidor: errorTexto.mensaje });
            this.editForm.controls.texto.markAsTouched();
          } else {
            this.errorEdicion.set(err.mensaje);
          }
        },
      });
  }

  motivoNoBorrable(respuesta: Respuesta): string | null {
    if (this.respuestas().length <= 2) {
      return 'La pregunta debe conservar al menos 2 opciones.';
    }
    if (this.esUnicaCorrecta(respuesta)) {
      return 'Es la única opción correcta de la pregunta.';
    }
    return null;
  }

  pedirConfirmacionBorrado(respuesta: Respuesta): void {
    this.anadiendo.set(false);
    this.cancelarEdicion();
    this.errorBorrado.set(null);
    this.confirmandoBorradoId.set(respuesta.id);
  }

  cancelarBorrado(): void {
    this.confirmandoBorradoId.set(null);
    this.errorBorrado.set(null);
  }

  confirmarBorrado(respuesta: Respuesta): void {
    this.errorBorrado.set(null);

    const motivo = this.motivoNoBorrable(respuesta);
    if (motivo) {
      this.errorBorrado.set(motivo);
      return;
    }

    this.borrando.set(true);

    this.preguntaService
      .deleteRespuesta(this.preguntaId(), respuesta.id, new HttpContext().set(SIN_AVISO_ERROR, true))
      .subscribe({
        next: () => {
          const lista = this.desdeApi().filter((r) => r.id !== respuesta.id);
          this.desdeApi.set(lista);
          this.respuestasCambiadas.emit(lista);
          this.borrando.set(false);
          this.confirmandoBorradoId.set(null);
          this.notificaciones.exito('Opción quitada', 'La opción se ha quitado de la pregunta.');
        },
        error: (err: ApiError) => {
          this.borrando.set(false);
          this.errorBorrado.set(err.mensaje);
        },
      });
  }

  private cargar(id: number): void {
    this.estado.set('cargando');
    this.mensajeError.set(null);
    this.anadiendo.set(false);
    this.editandoId.set(null);
    this.confirmandoBorradoId.set(null);

    this.preguntaService.getRespuestas(id, new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: (respuestas) => {
        this.desdeApi.set(respuestas);
        this.estado.set('listo');
      },
      error: (err: ApiError) => {
        if (err.status === 401 || err.status === 403) {
          this.estado.set('sin-permiso');
          this.mensajeError.set(err.mensaje);
          return;
        }
        this.estado.set('error');
        this.mensajeError.set(err.mensaje);
      },
    });
  }
}