import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Subject, debounceTime, distinctUntilChanged, forkJoin } from 'rxjs';
import { PreguntaResumen } from '../../../interfaces/pregunta';
import { PreguntaService } from '../../../services/pregunta';
import { Paginador } from '../../paginador/paginador';

type EstadoFiltro = 'todas' | 'activas' | 'inactivas';

@Component({
  selector: 'app-preguntas-page',
  standalone: true,
  imports: [FormsModule, RouterLink, DatePipe, Paginador],
  templateUrl: './preguntas-page.html',
  styleUrl: './preguntas-page.css',
})
export class PreguntasPage {
  private readonly preguntaService = inject(PreguntaService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly busqueda$ = new Subject<string>();

  readonly tamanoPagina = 10;

  readonly preguntas = signal<PreguntaResumen[]>([]);
  readonly pagina = signal(0);
  readonly totalPaginas = signal(0);
  readonly totalResultados = signal(0);
  readonly cargando = signal(false);

  readonly busqueda = signal('');
  readonly estado = signal<EstadoFiltro>('todas');

  readonly totalPreguntas = signal(0);
  readonly totalActivas = signal(0);
  readonly totalInactivas = signal(0);

  constructor() {
    this.busqueda$
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.pagina.set(0);
        this.cargar();
      });

    this.cargarMetricas();
    this.cargar();
  }

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.busqueda$.next(valor.trim());
  }

  cambiarEstado(valor: EstadoFiltro): void {
    this.estado.set(valor);
    this.pagina.set(0);
    this.cargar();
  }

  cambiarPagina(pagina: number): void {
    this.pagina.set(pagina);
    this.cargar();
  }

  limpiarFiltros(): void {
    this.busqueda.set('');
    this.busqueda$.next('');
    this.estado.set('todas');
    this.pagina.set(0);
    this.cargar();
  }

  verDetalle(id: number): void {
    this.router.navigate(['/preguntas', id]);
  }

  hayFiltros(): boolean {
    return this.busqueda().trim() !== '' || this.estado() !== 'todas';
  }

  private cargar(): void {
    this.cargando.set(true);

    this.preguntaService
      .getAll({
        texto: this.busqueda(),
        activa: this.activaSegunEstado(),
        page: this.pagina(),
        size: this.tamanoPagina,
      })
      .subscribe({
        next: (respuesta) => {
          this.preguntas.set(respuesta.content);
          this.totalPaginas.set(respuesta.totalPages);
          this.totalResultados.set(respuesta.totalElements);
          this.cargando.set(false);
        },
        error: () => {
          this.preguntas.set([]);
          this.totalPaginas.set(0);
          this.totalResultados.set(0);
          this.cargando.set(false);
        },
      });
  }

  private cargarMetricas(): void {
    forkJoin({
      todas: this.preguntaService.getAll({ size: 1 }),
      activas: this.preguntaService.getAll({ activa: true, size: 1 }),
      inactivas: this.preguntaService.getAll({ activa: false, size: 1 }),
    }).subscribe({
      next: ({ todas, activas, inactivas }) => {
        this.totalPreguntas.set(todas.totalElements);
        this.totalActivas.set(activas.totalElements);
        this.totalInactivas.set(inactivas.totalElements);
      },
    });
  }

  private activaSegunEstado(): boolean | null {
    switch (this.estado()) {
      case 'activas': return true;
      case 'inactivas': return false;
      default: return null;
    }
  }
}