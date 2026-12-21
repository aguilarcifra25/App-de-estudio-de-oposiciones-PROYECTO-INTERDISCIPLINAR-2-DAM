import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { UsuarioService } from '../../../services/usuario';
import { AuthService } from '../../../services/auth/login';
import { Usuario } from '../../../interfaces/usuario';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { CambiarPassword } from '../cambiar-password';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, PanelEstadisticasPage, CambiarPassword],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado del modal de eliminación de cuenta
  readonly mostrarModalEliminar = signal(false);
  readonly eliminando = signal(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  readonly esAdminProtegido = computed(
    () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
  );

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });
  }

  abrirModalEditar(): void {
    const actual = this.usuario();
    if (!actual) return;

    this.perfilForm.reset({
      nombre: actual.nombre,
      email: actual.email,
    });
    this.errorPerfil.set(null);
    this.exitoPerfil.set(null);
    this.mostrarModalEditar.set(true);
  }

  cerrarModalEditar(): void {
    this.mostrarModalEditar.set(false);
    this.errorPerfil.set(null);
  }

  guardarPerfil(): void {
    if (this.perfilForm.invalid) {
      this.perfilForm.markAllAsTouched();
      return;
    }

    this.guardandoPerfil.set(true);
    this.errorPerfil.set(null);
    this.exitoPerfil.set(null);

    const payload = this.perfilForm.getRawValue();

    this.usuarioService.updateMe(payload).subscribe({
      next: (res) => {
        if (res.token) {
          if (localStorage.getItem('jwt_token')) {
            localStorage.setItem('jwt_token', res.token);
          } else {
            sessionStorage.setItem('jwt_token', res.token);
          }
        }
        this.usuario.set(res.usuario);
        this.guardandoPerfil.set(false);
        this.exitoPerfil.set('Tus datos se han actualizado correctamente.');
        this.cerrarModalEditar();
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoPerfil.set(false);
        if (err.status === 409) {
          this.errorPerfil.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorPerfil.set('No se pudieron actualizar tus datos. Inténtalo de nuevo.');
        }
      },
    });
  }

  abrirModalPassword(): void {
    this.mostrarModalPassword.set(true);
  }

  cerrarModalPassword(): void {
    this.mostrarModalPassword.set(false);
  }

  abrirModalEliminar(): void {
    this.errorEliminar.set(null);
    this.mostrarModalEliminar.set(true);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.mostrarModalEliminar.set(false);
    this.errorEliminar.set(null);
  }

  confirmarEliminarCuenta(): void {
    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.deleteMe().subscribe({
      next: () => {
        this.eliminando.set(false);
        this.mostrarModalEliminar.set(false);
        this.authService.logout();
        this.router.navigate(['/login']);
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('Esta cuenta está protegida y no puede eliminarse.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar tu cuenta. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}