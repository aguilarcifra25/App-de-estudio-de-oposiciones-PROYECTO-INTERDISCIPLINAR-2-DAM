import { Component, OnInit, ElementRef, ViewChild, inject, signal } from '@angular/core';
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
  styleUrl: './historial-page.css',
})
export class HistorialPage implements OnInit {
  private readonly realizacionService = inject(RealizacionService);

  @ViewChild('confirmacion')
  private confirmacion!: ElementRef<HTMLDialogElement>;

  readonly pagina = signal<PageResponse<Realizacion> | null>(null);
  readonly paginaActual = signal(0);
  readonly error = signal<string | null>(null);
  readonly errorBorrado = signal<string | null>(null);
  readonly cargando = signal(false);
  readonly borrando = signal(false);
  readonly idSeleccionado = signal<number | null>(null);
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

  abrirConfirmacion(id: number): void {
    this.idSeleccionado.set(id);
    this.errorBorrado.set(null);
    this.confirmacion.nativeElement.showModal();
  }

  cerrarConfirmacion(): void {
    if (!this.borrando()) {
      this.confirmacion.nativeElement.close();
    }
  }

  alCerrarConfirmacion(): void {
    this.idSeleccionado.set(null);
    this.errorBorrado.set(null);
  }

  borrar(): void {
    const id = this.idSeleccionado();

    if (id === null || this.borrando()) return;

    this.borrando.set(true);
    this.errorBorrado.set(null);

    this.realizacionService.delete(id).subscribe({
      next: () => {
        this.borrando.set(false);
        this.confirmacion.nativeElement.close();

        const pagina = this.pagina();

        if (pagina?.content.length === 1 && this.paginaActual() > 0) {
          this.paginaActual.update((numero) => numero - 1);
        }

        this.cargar();
      },
      error: (error: ApiError) => {
        this.errorBorrado.set(error.mensaje);
        this.borrando.set(false);
      },
    });
  }
}