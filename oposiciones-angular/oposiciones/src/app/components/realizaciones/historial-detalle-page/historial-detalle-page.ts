import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RespuestaUsuarioService } from '../../../services/respuesta-usuario';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { RespuestaUsuario } from '../../../interfaces/respuesta-usuario';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-detalle-page',
  imports: [RouterLink],
  styleUrl: './historial-detalle-page.css',
  templateUrl: './historial-detalle-page.html',
})
export class HistorialDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);
  private readonly respuestaUsuarioService = inject(RespuestaUsuarioService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly respuestas = signal<RespuestaUsuario[]>([]);
  readonly error = signal<string | null>(null);
  readonly cargandoRespuestas = signal(false);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.realizacionService.getById(id).subscribe({
      next: (realizacion) => {
        this.realizacion.set(realizacion);

        if (realizacion.estado === 'ENVIADA') {
          this.cargarRespuestas(realizacion.id);
        }
      },
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }

  cargarRespuestas(id: number): void {
    this.cargandoRespuestas.set(true);

    this.respuestaUsuarioService.getAll(id).subscribe({
      next: (respuestas) => {
        this.respuestas.set(respuestas);
        this.cargandoRespuestas.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargandoRespuestas.set(false);
      },
    });
  }

  respuestaDe(preguntaId: number): RespuestaUsuario | undefined {
    return this.respuestas().find(
      (respuesta) => respuesta.preguntaId === preguntaId,
    );
  }

  opcionMarcada(preguntaId: number, opcionId: number): boolean {
    return this.respuestaDe(preguntaId)
      ?.opcionesIds.includes(opcionId) ?? false;
  }
}