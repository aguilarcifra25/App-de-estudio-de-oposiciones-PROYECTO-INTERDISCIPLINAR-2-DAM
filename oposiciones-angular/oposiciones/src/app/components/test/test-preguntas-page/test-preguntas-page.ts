import { DecimalPipe } from '@angular/common';
import {
  Component,
  computed,
  DestroyRef,
  ElementRef,
  inject,
  OnInit,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PreguntaTest, PreguntaTestUpdateRequest } from '../../../interfaces/pregunta-test';
import { PreguntaTestService } from '../../../services/preguntas-test';

@Component({
  selector: 'app-test-preguntas-page',
  standalone: true,
  imports: [RouterLink, DecimalPipe, ReactiveFormsModule],
  templateUrl: './test-preguntas-page.html',
  styleUrl: './test-preguntas-page.css',
})
export class TestPreguntasPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly preguntaTestService = inject(PreguntaTestService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly btnCancelarQuitar = viewChild<ElementRef<HTMLButtonElement>>('btnCancelarQuitar');

  readonly testId = signal<number | null>(null);
  readonly preguntas = signal<PreguntaTest[]>([]);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Estado de edición en línea (HU-29)
  readonly editandoPreguntaId = signal<number | null>(null);
  readonly guardandoId = signal<number | null>(null);
  readonly mensajeExito = signal<string | null>(null);

  // Estado de confirmación para quitar pregunta (HU-30)
  readonly preguntaAQuitar = signal<PreguntaTest | null>(null);
  readonly quitandoId = signal<number | null>(null);

  readonly preguntasOrdenadas = computed(() =>
    [...this.preguntas()].sort((a, b) => a.orden - b.orden)
  );

  readonly totalPuntos = computed(() =>
    this.preguntas().reduce((acc, p) => acc + (Number(p.puntuacion) || 0), 0)
  );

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
          this.preguntas.set([]);
          this.cargando.set(false);
          this.error.set('El identificador del test no es válido.');
          return;
        }

        this.testId.set(id);
        this.cargarPreguntas(id);
      });
  }

  cargarPreguntas(id?: number): void {
    const targetId = id ?? this.testId();
    if (!targetId) {
      return;
    }

    this.cargando.set(true);
    this.error.set(null);

    this.preguntaTestService.getAll(targetId).subscribe({
      next: (lista) => {
        this.preguntas.set(lista ?? []);
        this.cargando.set(false);
      },
      error: (err) => {
        this.preguntas.set([]);
        this.cargando.set(false);
        this.error.set(
          err?.mensaje ??
            (err?.status === 404
              ? 'No se ha encontrado el test solicitado.'
              : 'No se pudieron cargar las preguntas del test.')
        );
      },
    });
  }

  // --- HU-29: Edición en línea ---

  abrirEdicion(pregunta: PreguntaTest): void {
    this.mensajeExito.set(null);
    this.preguntaAQuitar.set(null);
    this.editandoPreguntaId.set(pregunta.preguntaId);
    this.form.reset({
      puntuacion: String(pregunta.puntuacion),
      orden: pregunta.orden,
    });
  }

  cancelarEdicion(): void {
    if (this.guardandoId() !== null) {
      return;
    }
    this.editandoPreguntaId.set(null);
    this.form.reset({
      puntuacion: '',
      orden: 1,
    });
  }

  mostrarError(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  guardarEdicion(preguntaId: number): void {
    const idTest = this.testId();
    if (!idTest || this.guardandoId() !== null) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const puntuacionNum = Number(String(raw.puntuacion).replace(',', '.'));
    const ordenNum = Number(raw.orden);

    if (
      Number.isNaN(puntuacionNum) ||
      puntuacionNum <= 0 ||
      Number.isNaN(ordenNum) ||
      ordenNum < 1
    ) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: PreguntaTestUpdateRequest = {
      puntuacion: puntuacionNum,
      orden: ordenNum,
    };

    this.guardandoId.set(preguntaId);
    this.mensajeExito.set(null);

    this.preguntaTestService.update(idTest, preguntaId, payload).subscribe({
      next: () => {
        this.guardandoId.set(null);
        this.editandoPreguntaId.set(null);
        this.mensajeExito.set('Pregunta actualizada correctamente.');
        this.cargarPreguntas(idTest);
      },
      error: () => {
        // El interceptor de errores ya muestra el único aviso con el "detail" de la API.
        this.guardandoId.set(null);
      },
    });
  }

  // --- HU-30: Quitar pregunta del test ---

  abrirConfirmacionQuitar(pregunta: PreguntaTest): void {
    this.mensajeExito.set(null);
    this.editandoPreguntaId.set(null);
    this.preguntaAQuitar.set(pregunta);

    // Foco inicial en el botón "Cancelar"
    setTimeout(() => {
      this.btnCancelarQuitar()?.nativeElement.focus();
    }, 0);
  }

  cancelarQuitar(): void {
    if (this.quitandoId() !== null) {
      return;
    }
    this.preguntaAQuitar.set(null);
  }

  confirmarQuitar(): void {
    const idTest = this.testId();
    const pregunta = this.preguntaAQuitar();
    if (!idTest || !pregunta || this.quitandoId() !== null) {
      return;
    }

    this.quitandoId.set(pregunta.preguntaId);
    this.mensajeExito.set(null);

    this.preguntaTestService.delete(idTest, pregunta.preguntaId).subscribe({
      next: () => {
        this.quitandoId.set(null);
        this.preguntaAQuitar.set(null);
        this.mensajeExito.set('Pregunta quitada del test.');
        this.cargarPreguntas(idTest);
      },
      error: () => {
        // El interceptor de errores ya muestra el único aviso con el "detail" de la API (409, 404, etc.).
        this.quitandoId.set(null);
        this.preguntaAQuitar.set(null);
      },
    });
  }
}