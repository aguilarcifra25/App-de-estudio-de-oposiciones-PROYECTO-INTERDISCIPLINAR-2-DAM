import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { EtiquetaNotaMedia } from '../../../interfaces/test';
import { TestService } from '../../../services/tests';

@Component({
  selector: 'app-nota-media-etiquetas-chart',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './nota-media-etiquetas-chart.html',
  styleUrl: './nota-media-etiquetas-chart.css',
})
export class NotaMediaEtiquetasChart implements OnInit {
  private readonly testService = inject(TestService);

  readonly datos = signal<EtiquetaNotaMedia[]>([]);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);
  readonly modoTabla = signal<boolean>(false);

  // Ordenadas de mayor a menor nota media para facilitar la lectura
  readonly datosOrdenados = computed(() =>
    [...this.datos()].sort((a, b) => b.notaMedia - a.notaMedia)
  );

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.testService.getNotasMediasPorEtiqueta().subscribe({
      next: (lista) => {
        this.datos.set(lista ?? []);
        this.cargando.set(false);
      },
      error: (err) => {
        this.datos.set([]);
        this.cargando.set(false);
        this.error.set(
          err?.mensaje ?? 'No se pudieron cargar tus notas medias por etiqueta.'
        );
      },
    });
  }

  alternarVista(): void {
    this.modoTabla.update((actual) => !actual);
  }

  porcentajeBarra(nota: number): number {
    const clamped = Math.max(0, Math.min(10, Number(nota) || 0));
    return clamped * 10;
  }

  esAprobado(nota: number): boolean {
    return nota >= 5;
  }
}