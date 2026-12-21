import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RespuestaUsuarioService } from '../../../services/respuesta-usuario';
import { Realizacion, RealizacionDetalle } from '../../../interfaces/realizacion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-examen-page',
  imports: [RouterLink],
  templateUrl: './examen-page.html',
})
export class ExamenPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);
  private readonly respuestaUsuarioService = inject(RespuestaUsuarioService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);
  readonly guardando = signal(false);
  readonly selecciones = signal<Record<number, number[]>>({});
  readonly respuestasGuardadas = signal<number[]>([]);
  readonly mensajesExito = signal<Record<number, string>>({});
  readonly mensajeEnvio = signal<string | null>(null);

  ngOnInit(): void {
    const testId = Number(this.route.snapshot.paramMap.get('testId'));

    this.realizacionService.crear(testId).subscribe({
      next: (realizacion) => this.realizacion.set(realizacion),
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }

  estaMarcada(preguntaId: number, opcionId: number): boolean {
    return this.selecciones()[preguntaId]?.includes(opcionId) ?? false;
  }

  cambiarSeleccion(
    preguntaId: number,
    opcionId: number,
    marcada: boolean,
  ): void {
    const opcionesActuales = this.selecciones()[preguntaId] ?? [];

    const nuevasOpciones = marcada
      ? [...opcionesActuales, opcionId]
      : opcionesActuales.filter((id) => id !== opcionId);

    this.selecciones.update((selecciones) => ({
      ...selecciones,
      [preguntaId]: nuevasOpciones,
    }));

    this.error.set(null);
    this.mensajesExito.update((mensajes) => ({
      ...mensajes,
      [preguntaId]: '',
    }));
  }

  guardarRespuesta(preguntaId: number): void {
    const opcionesIds = this.selecciones()[preguntaId] ?? [];
    const realizacion = this.realizacion();

    if (opcionesIds.length === 0) {
      this.error.set('Marca al menos una opción antes de guardar.');
      return;
    }

    if (!realizacion) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    const yaGuardada = this.respuestasGuardadas().includes(preguntaId);

    const peticion = yaGuardada
      ? this.respuestaUsuarioService.update(realizacion.id, preguntaId, {
          opcionesIds,
        })
      : this.respuestaUsuarioService.create(realizacion.id, {
          preguntaId,
          opcionesIds,
        });

    peticion.subscribe({
      next: () => {
        this.respuestasGuardadas.update((preguntas) =>
          preguntas.includes(preguntaId)
            ? preguntas
            : [...preguntas, preguntaId],
        );

        this.mensajesExito.update((mensajes) => ({
          ...mensajes,
          [preguntaId]: yaGuardada
            ? 'Respuesta actualizada.'
            : 'Respuesta guardada.',
        }));

        this.guardando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.guardando.set(false);
      },
    });
  }

  borrarRespuesta(preguntaId: number): void {
    const realizacion = this.realizacion();

    if (!realizacion) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    this.respuestaUsuarioService
      .delete(realizacion.id, preguntaId)
      .subscribe({
        next: () => {
          this.respuestasGuardadas.update((preguntas) =>
            preguntas.filter((id) => id !== preguntaId),
          );

          this.selecciones.update((selecciones) => {
            const nuevasSelecciones = { ...selecciones };
            delete nuevasSelecciones[preguntaId];
            return nuevasSelecciones;
          });

          this.mensajesExito.update((mensajes) => ({
            ...mensajes,
            [preguntaId]: 'Respuesta eliminada. La pregunta queda en blanco.',
          }));

          this.guardando.set(false);
        },
        error: (error: ApiError) => {
          this.error.set(error.mensaje);
          this.guardando.set(false);
        },
      });
  }

  enviarExamen(): void {
    const realizacionActual = this.realizacion();

    if (!realizacionActual) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    this.realizacionService.enviar(realizacionActual.id).subscribe({
      next: (resultado: Realizacion) => {
        this.realizacion.update((actual) =>
          actual ? { ...actual, ...resultado } : null,
        );

        this.mensajeEnvio.set(
          `Examen enviado. Nota: ${resultado.puntuacionObtenida} de ${resultado.puntuacionMaxima}.`,
        );

        this.guardando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.guardando.set(false);
      },
    });
  }
}