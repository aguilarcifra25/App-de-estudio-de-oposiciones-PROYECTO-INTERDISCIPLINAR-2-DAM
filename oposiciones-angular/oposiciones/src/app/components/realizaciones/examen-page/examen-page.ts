import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-examen-page',
  imports: [],
  templateUrl: './examen-page.html',
})
export class ExamenPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const testId = Number(this.route.snapshot.paramMap.get('testId'));

    this.realizacionService.crear(testId).subscribe({
      next: (r) => this.realizacion.set(r),
      error: (e: ApiError) => this.error.set(e.mensaje),
    });
  }
}