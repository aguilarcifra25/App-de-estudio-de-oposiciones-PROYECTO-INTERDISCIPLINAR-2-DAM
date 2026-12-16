import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Pregunta } from '../../../interfaces/pregunta';
import { PreguntaService } from '../../../services/pregunta';

@Component({
  selector: 'app-preguntas-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './preguntas-page.html',
  styleUrl: './preguntas-page.css',
})
export class PreguntasPage {
  private readonly preguntaService = inject(PreguntaService);

  readonly preguntas = signal<Pregunta[]>([]);
  readonly busqueda = signal<string>('');

  readonly totalPreguntas = computed(() => this.preguntas().length);
  readonly totalActivas = computed(() => this.preguntas().filter((p) => p.activa).length);
  readonly totalInactivas = computed(() => this.totalPreguntas() - this.totalActivas());

  readonly preguntasFiltradas = computed(() => {
    const texto = this.busqueda().trim().toLowerCase();
    if (!texto) return this.preguntas();
    return this.preguntas().filter((p) => p.enunciado.toLowerCase().includes(texto));
  });

  constructor() {
    this.preguntaService.getAll().subscribe({
      next: (preguntas) => this.preguntas.set(preguntas),
      error: () => this.preguntas.set([]),
    });
  }

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
  }
}