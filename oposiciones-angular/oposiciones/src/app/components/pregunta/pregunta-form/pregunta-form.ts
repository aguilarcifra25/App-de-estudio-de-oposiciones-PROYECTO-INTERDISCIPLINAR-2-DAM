import { Component, inject, signal } from '@angular/core';
import { HttpContext } from '@angular/common/http';
import {
  AbstractControl,
  FormArray,
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { PreguntaService } from '../../../services/pregunta';
import { NotificacionService } from '../../../services/notificacion';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaCreateRequest } from '../../../interfaces/pregunta';

const MIN_RESPUESTAS = 2;

const minimoRespuestas: ValidatorFn = (control: AbstractControl): ValidationErrors | null =>
  (control as FormArray).length < MIN_RESPUESTAS ? { minimoRespuestas: true } : null;

const algunaCorrecta: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const respuestas = (control as FormArray).controls;
  return respuestas.some((r) => r.get('correcta')?.value === true) ? null : { sinCorrecta: true };
};

@Component({
  selector: 'app-pregunta-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './pregunta-form.html',
  styleUrl: './pregunta-form.css',
})
export class PreguntaForm {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly preguntaService = inject(PreguntaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly router = inject(Router);

  readonly enviando = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  readonly form = this.fb.group({
    enunciado: ['', [Validators.required, Validators.maxLength(1000)]],
    explicacion: ['', [Validators.maxLength(2000)]],
    respuestas: this.fb.array<FormGroup>(
      [this.crearRespuesta(true), this.crearRespuesta(false)],
      { validators: [minimoRespuestas, algunaCorrecta] },
    ),
  });

  get respuestas(): FormArray<FormGroup> {
    return this.form.controls.respuestas;
  }

  crearRespuesta(correcta = false): FormGroup {
    return this.fb.group({
      texto: ['', [Validators.required, Validators.maxLength(500)]],
      correcta: [correcta],
    });
  }

  anadirRespuesta(): void {
    this.respuestas.push(this.crearRespuesta());
  }

  quitarRespuesta(indice: number): void {
    if (this.respuestas.length > MIN_RESPUESTAS) {
      this.respuestas.removeAt(indice);
    }
  }

  mostrarError(control: AbstractControl | null): boolean {
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  guardar(): void {
    this.errorGeneral.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valor = this.form.getRawValue();
    const payload: PreguntaCreateRequest = {
      enunciado: valor.enunciado.trim(),
      explicacion: valor.explicacion.trim() || null,
      respuestas: valor.respuestas.map((r) => ({
        texto: String(r['texto']).trim(),
        correcta: !!r['correcta'],
      })),
    };

    this.enviando.set(true);

    this.preguntaService
      .create(payload, new HttpContext().set(SIN_AVISO_ERROR, true))
      .subscribe({
        next: () => {
          this.notificaciones.exito('Pregunta creada', 'La pregunta se ha guardado en el banco.');
          this.router.navigate(['/preguntas']);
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
      const ruta = e.campo.replace(/\[(\d+)\]/g, '.$1');
      const control = this.form.get(ruta);
      if (control) {
        control.setErrors({ ...(control.errors ?? {}), servidor: e.mensaje });
        control.markAsTouched();
      } else {
        this.errorGeneral.set(e.mensaje);
      }
    }
  }
}