import { DecimalPipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PreguntaTest } from '../../../interfaces/pregunta-test';
import { PreguntaTestService } from '../../../services/preguntas-test';

@Component({
  selector: 'app-test-preguntas-page',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './test-preguntas-page.html',
  styleUrl: './test-preguntas-page.css',
})
export class TestPreguntasPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly preguntaTestService = inject(PreguntaTestService);
  private readonly destroyRef = inject(DestroyRef);

  readonly testId = signal<number | null>(null);
  readonly preguntas = signal<PreguntaTest[]>([]);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  readonly preguntasOrdenadas = computed(() =>
    [...this.preguntas()].sort((a, b) => a.orden - b.orden)
  );

  readonly totalPuntos = computed(() =>
    this.preguntas().reduce((acc, p) => acc + (Number(p.puntuacion) || 0), 0)
  );

  ngOnInit(): void {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const idParam = params.get('id');
        const id = Number(idParam);

        if (!idParam || Number.isNaN(id) || id <= 0) {
          this.testId.set(null);
          this.preguntas.set([]);
          this.cargando.set(false);
          this.error.set('El identificador del test no es válido.');
          return;
        }

        this.testId.set(id);
        this.cargarPreguntas(id);
      });
  }

  cargarPreguntas(id?: number): void {
    const targetId = id ?? this.testId();
    if (!targetId) {
      return;
    }

    this.cargando.set(true);
    this.error.set(null);

    this.preguntaTestService.getAll(targetId).subscribe({
      next: (lista) => {
        this.preguntas.set(lista ?? []);
        this.cargando.set(false);
      },
      error: (err) => {
        this.preguntas.set([]);
        this.cargando.set(false);
        if (err?.status === 404) {
          this.error.set('No se ha encontrado el test solicitado.');
        } else {
          this.error.set(
            err?.error?.detail ??
              err?.error?.message ??
              'No se pudieron cargar las preguntas del test.'
          );
        }
      },
    });
  }
}