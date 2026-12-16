import { Component, inject, signal } from '@angular/core';
import { HttpContext } from '@angular/common/http';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Pregunta, PreguntaUpdateRequest } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { NotificacionService } from '../../../services/notificacion';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';

@Component({
  selector: 'app-pregunta-editar',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './pregunta-editar.html',
  styleUrl: './pregunta-editar.css',
})
export class PreguntaEditar {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly preguntaService = inject(PreguntaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly id = Number(this.route.snapshot.paramMap.get('id'));

  readonly pregunta = signal<Pregunta | null>(null);
  readonly cargando = signal(true);
  readonly errorCarga = signal<string | null>(null);
  readonly enviando = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  readonly form = this.fb.group({
    enunciado: ['', [Validators.required, Validators.maxLength(1000)]],
    explicacion: ['', [Validators.maxLength(2000)]],
  });

  constructor() {
    if (!Number.isInteger(this.id) || this.id <= 0) {
      this.cargando.set(false);
      this.errorCarga.set('El identificador de la pregunta no es válido.');
      return;
    }

    this.preguntaService.getById(this.id, new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: (pregunta) => {
        this.pregunta.set(pregunta);
        this.form.setValue({
          enunciado: pregunta.enunciado,
          explicacion: pregunta.explicacion ?? '',
        });
        this.cargando.set(false);
      },
      error: (err: ApiError) => {
        this.errorCarga.set(err.mensaje);
        this.cargando.set(false);
      },
    });
  }

  mostrarError(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  guardar(): void {
    this.errorGeneral.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valor = this.form.getRawValue();
    const payload: PreguntaUpdateRequest = {
      enunciado: valor.enunciado.trim(),
      explicacion: valor.explicacion.trim() || null,
    };

    this.enviando.set(true);

    this.preguntaService
      .update(this.id, payload, new HttpContext().set(SIN_AVISO_ERROR, true))
      .subscribe({
        next: () => {
          this.notificaciones.exito('Pregunta actualizada', 'Los cambios se han guardado.');
          this.router.navigate(['/preguntas', this.id]);
        },
        error: (err: ApiError) => {
          this.enviando.set(false);
          this.aplicarErroresServidor(err);
        },
      });
  }

  private aplicarErroresServidor(err: ApiError): void {
    if (err.errores.length === 0) {
      this.errorGeneral.set(err.mensaje);
      return;
    }

    for (const e of err.errores) {
      const control = this.form.get(e.campo);
      if (control) {
        control.setErrors({ ...(control.errors ?? {}), servidor: e.mensaje });
        control.markAsTouched();
      } else {
        this.errorGeneral.set(e.mensaje);
      }
    }
  }
}