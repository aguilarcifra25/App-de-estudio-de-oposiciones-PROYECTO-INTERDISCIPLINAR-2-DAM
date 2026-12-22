import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../services/auth/login';

// Validador personalizado a nivel de grupo para comprobar que ambas contraseñas coinciden
export const passwordsMatchValidator: ValidatorFn = (
  control: AbstractControl
): ValidationErrors | null => {
  const password = control.get('password')?.value;
  const confirmarPassword = control.get('confirmarPassword')?.value;

  if (!password || !confirmarPassword) {
    return null;
  }

  return password === confirmarPassword ? null : { passwordsMismatch: true };
};

@Component({
  selector: 'app-register-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register-page.html',
  styleUrl: './register-page.css',
})
export class RegisterPage {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly mostrarPassword = signal(false);
  readonly mostrarConfirmarPassword = signal(false);
  readonly cargando = signal(false);
  readonly errorRegistro = signal<string | null>(null);
  readonly registroExitoso = signal(false);

  readonly registerForm = this.fb.nonNullable.group(
    {
      nombre: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
      confirmarPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatchValidator }
  );

  togglePassword(): void {
    this.mostrarPassword.update((v) => !v);
  }

  toggleConfirmarPassword(): void {
    this.mostrarConfirmarPassword.update((v) => !v);
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    this.errorRegistro.set(null);

    const { nombre, email, password } = this.registerForm.getRawValue();

    this.authService
      .register({
        nombre: nombre.trim(),
        email: email.trim().toLowerCase(),
        password,
      })
      .subscribe({
        next: () => {
          this.cargando.set(false);
          this.registroExitoso.set(true);
          // Redirige al login tras 1.5s para que el usuario vea la confirmación
          setTimeout(() => {
            this.router.navigate(['/login']);
          }, 1500);
        },
        error: (err: HttpErrorResponse) => {
          this.cargando.set(false);
          if (err.status === 409) {
            this.errorRegistro.set(
              err.error?.message ?? 'Ya existe un usuario registrado con ese correo electrónico.'
            );
          } else if (err.status === 400) {
            this.errorRegistro.set('Revisa los datos introducidos; algún campo no es válido.');
          } else {
            this.errorRegistro.set('No se pudo crear la cuenta. Inténtalo de nuevo más tarde.');
          }
        },
      });
  }
}