import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { HttpContext } from '@angular/common/http';
import { PreguntaFallada } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';

@Component({
  selector: 'app-preguntas-falladas-chart',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './preguntas-falladas-chart.html',
  styleUrl: './preguntas-falladas-chart.css',
})
export class PreguntasFalladasChart implements OnInit {
  private readonly preguntaService = inject(PreguntaService);

  readonly limite = input(5);

  readonly datos = signal<PreguntaFallada[]>([]);
  readonly cargando = signal(true);
  readonly error = signal<string | null>(null);
  readonly modoTabla = signal(false);

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.preguntaService.getMasFalladas(this.limite(), new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: (lista) => {
        this.datos.set(lista ?? []);
        this.cargando.set(false);
      },
      error: (err: ApiError) => {
        this.datos.set([]);
        this.cargando.set(false);
        this.error.set(err?.mensaje ?? 'No se han podido cargar tus preguntas más falladas.');
      },
    });
  }

  alternarVista(): void {
    this.modoTabla.update((actual) => !actual);
  }

  anchoBarra(porcentaje: number): number {
    return Math.max(0, Math.min(100, Number(porcentaje) || 0));
  }

  nivel(porcentaje: number): 'alto' | 'medio' | 'bajo' {
    if (porcentaje >= 70) return 'alto';
    if (porcentaje >= 40) return 'medio';
    return 'bajo';
  }
}