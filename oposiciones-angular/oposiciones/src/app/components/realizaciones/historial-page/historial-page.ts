import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { Realizacion } from '../../../interfaces/realizacion';
import { PageResponse } from '../../../interfaces/page-response';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-page',
  imports: [DatePipe, RouterLink],
  templateUrl: './historial-page.html',
})
export class HistorialPage implements OnInit {
  private readonly realizacionService = inject(RealizacionService);

  readonly pagina = signal<PageResponse<Realizacion> | null>(null);
  readonly paginaActual = signal(0);
  readonly error = signal<string | null>(null);
  readonly cargando = signal(false);
  readonly size = 10;

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.realizacionService.getAll(this.paginaActual(), this.size).subscribe({
      next: (pagina) => {
        this.pagina.set(pagina);
        this.cargando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargando.set(false);
      },
    });
  }

  anterior(): void {
    if (this.paginaActual() > 0) {
      this.paginaActual.update((pagina) => pagina - 1);
      this.cargar();
    }
  }

  siguiente(): void {
    const pagina = this.pagina();

    if (pagina && this.paginaActual() + 1 < pagina.totalPages) {
      this.paginaActual.update((pagina) => pagina + 1);
      this.cargar();
    }
  }
}