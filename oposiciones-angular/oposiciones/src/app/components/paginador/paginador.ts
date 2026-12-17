import { Component, computed, input, output } from '@angular/core';

@Component({
  selector: 'app-paginador',
  imports: [],
  templateUrl: './paginador.html',
})
export class Paginador {
  readonly pagina = input.required<number>();
  readonly totalPaginas = input.required<number>();
  readonly paginaCambiada = output<number>();

  readonly paginas = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i),
  );

  irA(pagina: number): void {
    if (pagina >= 0 && pagina < this.totalPaginas() && pagina !== this.pagina()) {
      this.paginaCambiada.emit(pagina);
    }
  }
}