import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RespuestaUsuarioService } from '../../../services/respuesta-usuario';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-examen-page',
  imports: [],
  templateUrl: './examen-page.html',
})
export class ExamenPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);
  private readonly respuestaUsuarioService = inject(RespuestaUsuarioService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);
  readonly guardando = signal(false);

  // Guarda las opciones marcadas por cada pregunta.
  readonly selecciones = signal<Record<number, number[]>>({});

  ngOnInit(): void {
    const testId = Number(this.route.snapshot.paramMap.get('testId'));

    this.realizacionService.crear(testId).subscribe({
      next: (r) => this.realizacion.set(r),
      error: (e: ApiError) => this.error.set(e.mensaje),
    });
  }

  estaMarcada(preguntaId: number, opcionId: number): boolean {
    return this.selecciones()[preguntaId]?.includes(opcionId) ?? false;
  }

  cambiarSeleccion(preguntaId: number, opcionId: number, marcada: boolean): void {
    const actual = this.selecciones()[preguntaId] ?? [];

    const nuevasOpciones = marcada
      ? [...actual, opcionId]
      : actual.filter((id) => id !== opcionId);

    this.selecciones.update((selecciones) => ({
      ...selecciones,
      [preguntaId]: nuevasOpciones,
    }));
  }

  guardarRespuesta(preguntaId: number): void {
    const opcionesIds = this.selecciones()[preguntaId] ?? [];

    if (opcionesIds.length === 0) {
      this.error.set('Marca al menos una opción antes de guardar.');
      return;
    }

    const realizacion = this.realizacion();
    if (!realizacion) return;

    this.error.set(null);
    this.guardando.set(true);

    this.respuestaUsuarioService.create(realizacion.id, {
      preguntaId,
      opcionesIds,
    }).subscribe({
      next: () => this.guardando.set(false),
      error: (e: ApiError) => {
        this.error.set(e.mensaje);
        this.guardando.set(false);
      },
    });
  }
}