import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Test } from '../../../interfaces/test';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { TestService } from '../../../services/tests'
import { EtiquetaService } from '../../../services/etiquetas';
import { Paginador } from '../../paginador/paginador';

@Component({
  selector: 'app-tests-page',
  imports: [RouterLink, Paginador],
  templateUrl: './tests-page.html',
  styleUrl: './tests-page.css',
})
export class TestsPage implements OnInit {
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);

  // Estado del catálogo
  readonly tests = signal<Test[]>([]);
  readonly pagina = signal<number>(0);
  readonly totalPaginas = signal<number>(0);
  readonly totalElementos = signal<number>(0);
  readonly tamanoPagina = 9;

  // Estado de etiquetas y filtro
  readonly etiquetas = signal<Etiqueta[]>([]);
  readonly etiquetaSeleccionada = signal<number | undefined>(undefined);

  // Estado de carga y errores
  readonly cargando = signal<boolean>(false);
  readonly error = signal<string | null>(null);

  constructor() {
    // Se ejecuta inicialmente al crear el componente y cada vez que cambian pagina() o etiquetaSeleccionada()
    effect(() => {
      const paginaActual = this.pagina();
      const etiquetaId = this.etiquetaSeleccionada();
      this.cargarTests(paginaActual, etiquetaId);
    });
  }

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

  private cargarEtiquetas(): void {
    this.etiquetaService.getAll().subscribe({
      next: (lista) => this.etiquetas.set(lista),
      error: () => {
        // Si fallan las etiquetas no bloqueamos el catálogo, dejamos el desplegable vacío
        this.etiquetas.set([]);
      },
    });
  }

  private cargarTests(page: number, etiquetaId?: number): void {
    this.cargando.set(true);
    this.error.set(null);

    this.testService
      .getAll({
        page,
        size: this.tamanoPagina,
        etiquetaId,
      })
      .subscribe({
        next: (respuesta) => {
          this.tests.set(respuesta.content);
          this.totalPaginas.set(respuesta.totalPages);
          this.totalElementos.set(respuesta.totalElements);
          this.cargando.set(false);
        },
        error: (err) => {
          this.tests.set([]);
          this.totalPaginas.set(0);
          this.totalElementos.set(0);
          this.error.set(
            err?.error?.message ?? 'No se pudieron cargar los tests. Inténtalo de nuevo más tarde.'
          );
          this.cargando.set(false);
        },
      });
  }

  onEtiquetaChange(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value;
    const etiquetaId = valor === '' ? undefined : Number(valor);

    this.pagina.set(0);
    this.etiquetaSeleccionada.set(etiquetaId);
  }

  onPaginaCambiada(nuevaPagina: number): void {
    this.pagina.set(nuevaPagina);
  }
  
}