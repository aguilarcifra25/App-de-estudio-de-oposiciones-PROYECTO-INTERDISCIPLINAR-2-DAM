import { Component, OnInit, inject, signal } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartData, ChartOptions } from 'chart.js';
import { EstadisticasEvolucionService } from '../../../services/estadisticas-evolucion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-evolucion-notas',
  imports: [BaseChartDirective],
  templateUrl: './evolucion-notas.html',
})
export class EvolucionNotas implements OnInit {
  private readonly service = inject(EstadisticasEvolucionService);

  readonly hayDatos = signal(false);
  readonly error = signal<string | null>(null);

  readonly datos = signal<ChartData<'line'>>({
    labels: [],
    datasets: [],
  });

  readonly opciones: ChartOptions<'line'> = {
    responsive: true,
    scales: {
      y: {
        min: 0,
        max: 10,
      },
    },
  };

  ngOnInit(): void {
    this.service.getEvolucion().subscribe({
      next: (notas) => {
        this.hayDatos.set(notas.length > 0);

        this.datos.set({
          labels: notas.map((nota) =>
            new Date(nota.fechaEnvio).toLocaleDateString('es-ES'),
          ),
          datasets: [
            {
              label: 'Nota sobre 10',
              data: notas.map((nota) =>
                nota.puntuacionMaxima > 0
                  ? Number(
                      (
                        (nota.puntuacionObtenida / nota.puntuacionMaxima) * 10
                      ).toFixed(2),
                    )
                  : 0,
              ),
              borderColor: '#2563eb',
              backgroundColor: '#2563eb',
              tension: 0.2,
            },
          ],
        });
      },
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }
}