import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pregunta } from '../../../interfaces/pregunta';

@Component({
  selector: 'app-preguntas-page',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './preguntas-page.html',
  styleUrl: './preguntas-page.css',
})
export class PreguntasPage {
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

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
  }
}