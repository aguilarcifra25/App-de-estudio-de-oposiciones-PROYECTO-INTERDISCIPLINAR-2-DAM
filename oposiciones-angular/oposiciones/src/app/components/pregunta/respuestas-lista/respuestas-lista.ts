import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { HttpContext } from '@angular/common/http';
import { Respuesta } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';

type Estado = 'cargando' | 'listo' | 'sin-permiso' | 'error';

@Component({
  selector: 'app-respuestas-lista',
  standalone: true,
  imports: [],
  templateUrl: './respuestas-lista.html',
  styleUrl: './respuestas-lista.css',
})
export class RespuestasLista {
  private readonly preguntaService = inject(PreguntaService);

  readonly preguntaId = input.required<number>();
  readonly respaldo = input<Respuesta[]>([]);

  readonly estado = signal<Estado>('cargando');
  readonly desdeApi = signal<Respuesta[]>([]);
  readonly mensajeError = signal<string | null>(null);

  readonly respuestas = computed(() =>
    this.estado() === 'sin-permiso' ? this.respaldo() : this.desdeApi(),
  );
  readonly numCorrectas = computed(() => this.respuestas().filter((r) => r.correcta).length);
  readonly numInactivas = computed(() => this.respuestas().filter((r) => !r.activa).length);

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

  private cargar(id: number): void {
    this.estado.set('cargando');
    this.mensajeError.set(null);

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