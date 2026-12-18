import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-detalle-page',
  imports: [DatePipe, RouterLink],
  templateUrl: './historial-detalle-page.html',
})
export class HistorialDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.realizacionService.getById(id).subscribe({
      next: (realizacion) => this.realizacion.set(realizacion),
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }
}