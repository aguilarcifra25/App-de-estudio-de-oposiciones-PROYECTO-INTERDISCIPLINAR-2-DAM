import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpContext } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Pregunta, Respuesta } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { NotificacionService } from '../../../services/notificacion';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';
import { RespuestasLista } from '../respuestas-lista/respuestas-lista';

@Component({
  selector: 'app-pregunta-detalle',
  standalone: true,
  imports: [RouterLink, DatePipe, RespuestasLista],
  templateUrl: './pregunta-detalle.html',
  styleUrl: './pregunta-detalle.css',
})
export class PreguntaDetalle {
  private readonly preguntaService = inject(PreguntaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly pregunta = signal<Pregunta | null>(null);
  readonly cargando = signal(true);
  readonly error = signal<string | null>(null);

  readonly confirmandoBorrado = signal(false);
  readonly borrando = signal(false);
  readonly errorBorrado = signal<string | null>(null);

  readonly respuestas = computed(() => this.pregunta()?.respuestas ?? []);
  readonly numCorrectas = computed(() => this.respuestas().filter((r) => r.correcta).length);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isInteger(id) || id <= 0) {
      this.cargando.set(false);
      this.error.set('El identificador de la pregunta no es válido.');
      return;
    }

    this.preguntaService.getById(id, new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: (pregunta) => {
        this.pregunta.set(pregunta);
        this.cargando.set(false);
      },
      error: (err: ApiError) => {
        this.error.set(err.mensaje);
        this.cargando.set(false);
      },
    });
  }

  actualizarRespuestas(respuestas: Respuesta[]): void {
    this.pregunta.update((p) => (p ? { ...p, respuestas } : p));
  }

  pedirBorrado(): void {
    this.errorBorrado.set(null);
    this.confirmandoBorrado.set(true);
  }

  cancelarBorrado(): void {
    if (this.borrando()) return;
    this.confirmandoBorrado.set(false);
    this.errorBorrado.set(null);
  }

  confirmarBorrado(): void {
    const pregunta = this.pregunta();
    if (!pregunta || this.borrando()) return;

    this.borrando.set(true);
    this.errorBorrado.set(null);

    this.preguntaService.delete(pregunta.id, new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: () => {
        this.borrando.set(false);
        this.confirmandoBorrado.set(false);
        this.notificaciones.exito('Pregunta borrada', `La pregunta #${pregunta.id} se ha borrado correctamente`);
        this.router.navigate(['/preguntas']);
      },
      error: (err: ApiError) => {
        this.borrando.set(false);
        this.errorBorrado.set(err.mensaje);
      },
    });
  }
}