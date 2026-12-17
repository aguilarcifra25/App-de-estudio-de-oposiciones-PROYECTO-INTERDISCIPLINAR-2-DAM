import { Component, effect, inject, input, OnInit, output, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { TestCreateRequest, TestUpdateRequest } from '../../../interfaces/test';
import { EtiquetaService } from '../../../services/etiquetas';
import { TestService } from '../../../services/tests';

export interface TestFormValue {
  nombre: string;
  descripcion?: string | null;
  etiquetaIds: number[];
}

@Component({
  selector: 'app-test-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './test-form.html',
})
export class TestForm implements OnInit {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);
  private readonly router = inject(Router);

  readonly modoEdicion = input<boolean>(false);
  readonly valorInicial = input<TestFormValue | null>(null);
  readonly enviandoExterno = input<boolean>(false);
  readonly errorExterno = input<string | null>(null);
  readonly enlaceCancelar = input<string | unknown[]>('/test');

  readonly guardar = output<TestFormValue>();

  readonly etiquetas = signal<Etiqueta[]>([]);
  readonly enviandoInterno = signal<boolean>(false);

  readonly form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: ['', [Validators.maxLength(1000)]],
    etiquetaIds: [[] as number[]],
  });

  constructor() {
    effect(() => {
      const inicial = this.valorInicial();
      if (inicial) {
        this.form.patchValue({
          nombre: inicial.nombre ?? '',
          descripcion: inicial.descripcion ?? '',
          etiquetaIds: inicial.etiquetaIds ?? [],
        });
      }
    });
  }

  ngOnInit(): void {
    this.etiquetaService.getAll().subscribe((lista) => {
      this.etiquetas.set(lista);
    });
  }

  get enviando(): boolean {
    return this.modoEdicion() ? this.enviandoExterno() : this.enviandoInterno();
  }

  mostrarError(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  estaSeleccionada(id: number): boolean {
    return this.form.controls.etiquetaIds.value.includes(id);
  }

  toggleEtiqueta(id: number, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    const actuales = this.form.controls.etiquetaIds.value;
    const actualizadas = checked
      ? [...actuales, id]
      : actuales.filter((etiquetaId) => etiquetaId !== id);
    this.form.controls.etiquetaIds.setValue(actualizadas);
    this.form.controls.etiquetaIds.markAsDirty();
  }

  onSubmit(): void {
    if (this.form.invalid || this.enviando) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const payload: TestFormValue = {
      nombre: raw.nombre.trim(),
      descripcion: raw.descripcion.trim() || null,
      etiquetaIds: raw.etiquetaIds ?? [],
    };

    if (this.modoEdicion()) {
      this.guardar.emit(payload);
      return;
    }

    this.enviandoInterno.set(true);
    const createPayload: TestCreateRequest = {
      nombre: payload.nombre,
      descripcion: payload.descripcion,
      etiquetaIds: payload.etiquetaIds,
    };

    this.testService.create(createPayload).subscribe({
      next: () => {
        this.enviandoInterno.set(false);
        this.router.navigate(['/test']);
      },
      error: () => {
        this.enviandoInterno.set(false);
      },
    });
  }
}