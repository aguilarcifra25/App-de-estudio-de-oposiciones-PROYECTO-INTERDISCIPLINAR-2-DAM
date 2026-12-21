import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RepasoService } from '../../../services/repaso';
import { PreguntaRepaso } from '../../../interfaces/repaso';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-repaso-page',
  imports: [RouterLink],
  templateUrl: './repaso-page.html',
})
export class RepasoPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly repasoService = inject(RepasoService);

  readonly preguntas = signal<PreguntaRepaso[]>([]);
  readonly solucionesVisibles = signal<number[]>([]);
  readonly error = signal<string | null>(null);
  readonly cargando = signal(true);

  ngOnInit(): void {
    const realizacionId = Number(this.route.snapshot.paramMap.get('realizacionId'));

    this.repasoService.obtener(realizacionId).subscribe({
      next: (preguntas) => {
        this.preguntas.set(preguntas);
        this.cargando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargando.set(false);
      },
    });
  }

  mostrarSolucion(id: number): void {
    this.solucionesVisibles.update((ids) =>
      ids.includes(id)
        ? ids.filter((actual) => actual !== id)
        : [...ids, id],
    );
  }
}