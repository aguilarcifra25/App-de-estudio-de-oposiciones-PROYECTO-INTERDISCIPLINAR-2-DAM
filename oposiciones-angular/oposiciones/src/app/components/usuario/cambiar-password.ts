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
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../services/usuario';

export const passwordsMatchValidator: ValidatorFn = (
    control: AbstractControl
): ValidationErrors | null => {
    const passwordNueva = control.get('passwordNueva')?.value;
    const confirmarPassword = control.get('confirmarPassword')?.value;

    if (!passwordNueva || !confirmarPassword) {
        return null;
    }

    return passwordNueva === confirmarPassword ? null : { passwordsMismatch: true };
};

export const passwordDistintaValidator: ValidatorFn = (
    control: AbstractControl
): ValidationErrors | null => {
    const passwordActual = control.get('passwordActual')?.value;
    const passwordNueva = control.get('passwordNueva')?.value;

    if (!passwordActual || !passwordNueva) {
        return null;
    }

    return passwordActual !== passwordNueva ? null : { sameAsCurrent: true };
};

@Component({
    selector: 'app-cambiar-password',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule],
    templateUrl: './cambiar-password.html',
    styleUrl: './cambiar-password.css',
})
export class CambiarPassword {
    private readonly fb = inject(FormBuilder);
    private readonly usuarioService = inject(UsuarioService);

    readonly mostrarActual = signal(false);
    readonly mostrarNueva = signal(false);
    readonly mostrarConfirmar = signal(false);
    readonly cargando = signal(false);
    readonly errorMensaje = signal<string | null>(null);
    readonly exitoMensaje = signal<string | null>(null);

    readonly passwordForm = this.fb.nonNullable.group(
        {
            passwordActual: ['', [Validators.required]],
            passwordNueva: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
            confirmarPassword: ['', [Validators.required]],
        },
        { validators: [passwordsMatchValidator, passwordDistintaValidator] }
    );

    toggleActual(): void {
        this.mostrarActual.update((v) => !v);
    }

    toggleNueva(): void {
        this.mostrarNueva.update((v) => !v);
    }

    toggleConfirmar(): void {
        this.mostrarConfirmar.update((v) => !v);
    }

    onSubmit(): void {
        if (this.passwordForm.invalid) {
            this.passwordForm.markAllAsTouched();
            return;
        }

        this.cargando.set(true);
        this.errorMensaje.set(null);
        this.exitoMensaje.set(null);

        const { passwordActual, passwordNueva } = this.passwordForm.getRawValue();

        this.usuarioService
            .cambiarPassword({ passwordActual, passwordNueva })
            .subscribe({
                next: () => {
                    this.cargando.set(false);
                    this.exitoMensaje.set('Tu contraseña se ha actualizado correctamente.');
                    this.passwordForm.reset();
                },
                error: (err: HttpErrorResponse) => {
                    this.cargando.set(false);
                    if (err.status === 400 || err.status === 401 || err.status === 403) {
                        this.errorMensaje.set(
                            err.error?.message ?? 'La contraseña actual no es correcta o la nueva no cumple los requisitos.'
                        );
                    } else {
                        this.errorMensaje.set('No se pudo actualizar la contraseña. Inténtalo de nuevo más tarde.');
                    }
                },
            });
    }


}