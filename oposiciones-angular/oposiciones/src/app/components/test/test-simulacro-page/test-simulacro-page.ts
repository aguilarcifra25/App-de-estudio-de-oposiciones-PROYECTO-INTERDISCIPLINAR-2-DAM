import { Component, inject, OnInit, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { SimulacroCreateRequest, Test } from '../../../interfaces/test';
import { EtiquetaService } from '../../../services/etiquetas';
import { TestService } from '../../../services/tests';

@Component({
  selector: 'app-test-simulacro-page',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './test-simulacro-page.html',
})
export class TestSimulacroPage implements OnInit {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);

  readonly etiquetas = signal<Etiqueta[]>([]);
  readonly cargandoEtiquetas = signal<boolean>(true);
  readonly enviando = signal<boolean>(false);
  readonly testCreado = signal<Test | null>(null);

  readonly form = this.fb.group({
    etiquetaId: ['', [Validators.required]],
    numeroPreguntas: [
      10,
      [
        Validators.required,
        Validators.min(1),
        Validators.max(100),
        Validators.pattern(/^\d+$/),
      ],
    ],
  });

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

  private cargarEtiquetas(): void {
    this.cargandoEtiquetas.set(true);
    this.etiquetaService.getAll().subscribe({
      next: (lista) => {
        this.etiquetas.set(lista ?? []);
        this.cargandoEtiquetas.set(false);
      },
      error: () => {
        this.etiquetas.set([]);
        this.cargandoEtiquetas.set(false);
      },
    });
  }

  mostrarError(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  onSubmit(): void {
    if (this.enviando()) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const etiquetaIdNum = Number(raw.etiquetaId);
    const numeroPreguntasNum = Number(raw.numeroPreguntas);

    if (
      Number.isNaN(etiquetaIdNum) ||
      etiquetaIdNum <= 0 ||
      Number.isNaN(numeroPreguntasNum) ||
      numeroPreguntasNum < 1
    ) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: SimulacroCreateRequest = {
      etiquetaId: etiquetaIdNum,
      numeroPreguntas: numeroPreguntasNum,
    };

    this.enviando.set(true);
    this.testCreado.set(null);

    this.testService.crearSimulacro(payload).subscribe({
      next: (creado) => {
        this.enviando.set(false);
        this.testCreado.set(creado);
      },
      error: () => {
        // El interceptor de errores (Carril B) ya muestra el único aviso con el "detail" de la API.
        this.enviando.set(false);
      },
    });
  }

  nuevoSimulacro(): void {
    this.testCreado.set(null);
    this.form.reset({
      etiquetaId: '',
      numeroPreguntas: 10,
    });
  }
}