import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { EstadisticasSemanal } from '../../../services/estadisticas-semanal';
import { TestsPorSemana } from '../../../interfaces/estadistica';
import { EvolucionNotas } from '../evolucion-notas/evolucion-notas';
import { NotaMediaEtiquetasChart } from '../../test/nota-media-etiquetas-chart/nota-media-etiquetas-chart';
import { PreguntasFalladasChart } from '../../pregunta/preguntas-falladas-chart/preguntas-falladas-chart';

@Component({
  selector: 'app-panel-estadisticas-page',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    EvolucionNotas,
    NotaMediaEtiquetasChart,
    PreguntasFalladasChart,
  ],
  templateUrl: './panel-estadisticas-page.html',
  styleUrl: './panel-estadisticas-page.css',
})
export class PanelEstadisticasPage implements OnInit {
  private readonly estadisticasSemanal = inject(EstadisticasSemanal);

  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  ngOnInit(): void {
    this.cargarActividadSemanal();
  }

  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasSemanal
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }

  formatearFechaSemana(anio: number, semana: number): string {
    // Calcula el lunes de la semana ISO indicada
    const jan4 = new Date(Date.UTC(anio, 0, 4));
    const dayOfWeek = jan4.getUTCDay() || 7; // 1 = lunes ... 7 = domingo
    const firstMonday = new Date(jan4);
    firstMonday.setUTCDate(jan4.getUTCDate() - dayOfWeek + 1);

    const monday = new Date(firstMonday);
    monday.setUTCDate(firstMonday.getUTCDate() + (semana - 1) * 7);

    return monday.toLocaleDateString('es-ES', {
      day: 'numeric',
      month: 'short',
      timeZone: 'UTC',
    });
  }
}