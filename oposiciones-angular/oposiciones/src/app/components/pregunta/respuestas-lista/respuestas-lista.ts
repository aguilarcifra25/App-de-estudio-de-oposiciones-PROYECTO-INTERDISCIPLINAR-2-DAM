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

  private cargar(id: number): void {
    this.estado.set('cargando');
    this.mensajeError.set(null);
    this.anadiendo.set(false);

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