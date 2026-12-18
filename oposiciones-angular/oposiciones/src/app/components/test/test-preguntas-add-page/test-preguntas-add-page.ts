import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PreguntaResumen } from '../../../interfaces/pregunta';
import { PreguntaTestCreateRequest } from '../../../interfaces/pregunta-test';
import { TestDetalle } from '../../../interfaces/test';
import { PreguntaService } from '../../../services/pregunta';
import { PreguntaTestService } from '../../../services/preguntas-test';
import { TestService } from '../../../services/tests';
import { Paginador } from '../../paginador/paginador';

@Component({
  selector: 'app-test-preguntas-add-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, Paginador],
  templateUrl: './test-preguntas-add-page.html',
  styleUrl: './test-preguntas-add-page.css',
})
export class TestPreguntasAddPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly testService = inject(TestService);
  private readonly preguntaService = inject(PreguntaService);
  private readonly preguntaTestService = inject(PreguntaTestService);
  private readonly destroyRef = inject(DestroyRef);

  readonly testId = signal<number | null>(null);
  readonly test = signal<TestDetalle | null>(null);
  readonly cargandoTest = signal<boolean>(true);
  readonly errorTest = signal<string | null>(null);

  readonly preguntas = signal<PreguntaResumen[]>([]);
  readonly cargandoBanco = signal<boolean>(false);
  readonly errorBanco = signal<string | null>(null);
  readonly pagina = signal<number>(0);
  readonly totalPaginas = signal<number>(0);

  // Estado local de la UI para filas y feedback
  readonly preguntaActivaId = signal<number | null>(null);
  readonly preguntasAnadidasIds = signal<number[]>([]);
  readonly enviandoId = signal<number | null>(null);
  readonly mensajeExito = signal<string | null>(null);
  readonly errorGuardar = signal<string | null>(null);

  readonly form = this.fb.group({
    puntuacion: [
      '',
      [
        Validators.required,
        Validators.min(0.01),
        Validators.pattern(/^\d+([.,]\d{1,2})?$/),
      ],
    ],
    orden: [
      1,
      [
        Validators.required,
        Validators.min(1),
        Validators.pattern(/^\d+$/),
      ],
    ],
  });

  ngOnInit(): void {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const idParam = params.get('id');
        const id = Number(idParam);

        if (!idParam || Number.isNaN(id) || id <= 0) {
          this.testId.set(null);
          this.test.set(null);
          this.cargandoTest.set(false);
          this.errorTest.set('El identificador del test no es válido.');
          return;
        }

        this.testId.set(id);
        this.cargarTest(id);
      });
  }

  private cargarTest(id: number): void {
    this.cargandoTest.set(true);
    this.errorTest.set(null);
    this.test.set(null);

    this.testService.getById(id).subscribe({
      next: (detalle) => {
        this.test.set(detalle);
        this.preguntasAnadidasIds.set(
          (detalle.preguntas ?? []).map((p) => p.preguntaId)
        );
        this.cargandoTest.set(false);
        this.cargarBanco(0);
      },
      error: (err) => {
        this.test.set(null);
        this.cargandoTest.set(false);
        if (err?.status === 404) {
          this.errorTest.set('No se ha encontrado el test solicitado.');
        } else {
          this.errorTest.set(
            err?.error?.detail ??
              err?.error?.message ??
              'No se pudo cargar el test. Inténtalo de nuevo más tarde.'
          );
        }
      },
    });
  }

  cargarBanco(pagina: number): void {
    this.cargandoBanco.set(true);
    this.errorBanco.set(null);

    this.preguntaService.getAll({ page: pagina, size: 10 }).subscribe({
      next: (res) => {
        this.preguntas.set(res.content ?? []);
        this.pagina.set(pagina);
        this.totalPaginas.set(res.totalPages ?? 0);
        this.cargandoBanco.set(false);
      },
      error: (err) => {
        this.preguntas.set([]);
        this.cargandoBanco.set(false);
        this.errorBanco.set(
          err?.error?.detail ??
            err?.error?.message ??
            'No se pudo cargar el banco de preguntas.'
        );
      },
    });
  }

  estaAnadida(preguntaId: number): boolean {
    return this.preguntasAnadidasIds().includes(preguntaId);
  }

  abrirFormulario(preguntaId: number): void {
    if (this.estaAnadida(preguntaId)) {
      return;
    }
    this.mensajeExito.set(null);
    this.errorGuardar.set(null);
    this.preguntaActivaId.set(preguntaId);
    this.form.reset({
      puntuacion: '',
      orden: 1,
    });
  }

  cancelarFormulario(): void {
    this.preguntaActivaId.set(null);
    this.errorGuardar.set(null);
    this.form.reset({
      puntuacion: '',
      orden: 1,
    });
  }

  mostrarError(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  guardarPregunta(preguntaId: number): void {
    const idTest = this.testId();
    if (!idTest || this.enviandoId() !== null) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const puntuacionNum = Number(String(raw.puntuacion).replace(',', '.'));
    const ordenNum = Number(raw.orden);

    if (Number.isNaN(puntuacionNum) || puntuacionNum <= 0 || Number.isNaN(ordenNum) || ordenNum < 1) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: PreguntaTestCreateRequest = {
      preguntaId,
      puntuacion: puntuacionNum,
      orden: ordenNum,
    };

    this.enviandoId.set(preguntaId);
    this.errorGuardar.set(null);
    this.mensajeExito.set(null);

    this.preguntaTestService.create(idTest, payload).subscribe({
      next: () => {
        this.enviandoId.set(null);
        this.preguntasAnadidasIds.update((ids) =>
          ids.includes(preguntaId) ? ids : [...ids, preguntaId]
        );
        this.preguntaActivaId.set(null);
        this.mensajeExito.set('Pregunta añadida al test correctamente.');
      },
      error: (err) => {
        this.enviandoId.set(null);
        // En 409 (y cualquier otro error) se mantiene abierto el formulario y sus valores
        const detalle =
          err?.error?.detail ??
          err?.error?.message ??
          'No se pudo añadir la pregunta al test.';
        this.errorGuardar.set(detalle);
      },
    });
  }
}