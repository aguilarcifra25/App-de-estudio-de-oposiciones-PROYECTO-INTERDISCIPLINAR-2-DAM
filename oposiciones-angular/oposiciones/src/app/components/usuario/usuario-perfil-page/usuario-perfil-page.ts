import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario';
import { EstadisticasSemanal } from '../../../services/estadisticas-semanal';
import { Usuario } from '../../../interfaces/usuario';
import { TestsPorSemana } from '../../../interfaces/estadistica';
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
  private readonly estadisticasService = inject(EstadisticasSemanal);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado de la actividad semanal (Spring Boot: GET /estadisticas/tests-por-semana)
  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });

    this.cargarActividadSemanal();
  }

  // --- Actividad semanal ---
  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasService
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }

  // --- Edición de perfil y contraseña ---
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
}