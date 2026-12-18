import { Component, computed, DestroyRef, ElementRef, inject, OnInit, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TestDetalle } from '../../../interfaces/test';
import { TestService } from '../../../services/tests';
import { UsuarioService } from '../../../services/usuario';

@Component({
  selector: 'app-test-detail-page',
  imports: [RouterLink],
  templateUrl: './test-detail-page.html',
  styleUrl: './test-detail-page.css',
})
export class TestDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly testService = inject(TestService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly destroyRef = inject(DestroyRef);

  readonly btnCancelarBorrar = viewChild<ElementRef<HTMLButtonElement>>('btnCancelarBorrar');

  readonly test = signal<TestDetalle | null>(null);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);
  readonly mensajeExito = signal<string | null>(null);
  readonly esAdmin = signal<boolean>(false);

  readonly mostrarConfirmacionBorrar = signal<boolean>(false);
  readonly borrando = signal<boolean>(false);

  // Preguntas ordenadas ascendentemente por el campo 'orden'
  readonly preguntasOrdenadas = computed(() => {
    const detalle = this.test();
    if (!detalle?.preguntas) {
      return [];
    }
    return [...detalle.preguntas]
      .filter((p) => this.esAdmin() || p.activa !== false)
      .sort((a, b) => a.orden - b.orden);
  });

  ngOnInit(): void {
    this.usuarioService
      .getMe()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (usuario) => this.esAdmin.set(usuario.rol === 'ADMIN'),
        error: () => this.esAdmin.set(false),
      });

    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const idParam = params.get('id');
        const id = Number(idParam);

        if (!idParam || Number.isNaN(id) || id <= 0) {
          this.test.set(null);
          this.cargando.set(false);
          this.error.set('El identificador del test no es válido.');
          return;
        }

        this.cargarDetalle(id);
      });
  }

  abrirConfirmacionBorrar(): void {
    if (!this.esAdmin() || !this.test()) {
      return;
    }
    this.mensajeExito.set(null);
    this.mostrarConfirmacionBorrar.set(true);

    setTimeout(() => {
      this.btnCancelarBorrar()?.nativeElement.focus();
    }, 0);
  }

  cancelarBorrar(): void {
    if (this.borrando()) {
      return;
    }
    this.mostrarConfirmacionBorrar.set(false);
  }

  confirmarBorrar(): void {
    const detalle = this.test();
    if (!this.esAdmin() || !detalle || this.borrando()) {
      return;
    }

    this.borrando.set(true);
    this.error.set(null);

    this.testService.delete(detalle.id).subscribe({
      next: () => {
        this.borrando.set(false);
        this.mostrarConfirmacionBorrar.set(false);
        this.router.navigate(['/test']);
      },
      error: (err) => {
        this.borrando.set(false);
        this.mostrarConfirmacionBorrar.set(false);
        this.error.set(
          err?.error?.message ?? 'No se pudo borrar el test. Inténtalo de nuevo más tarde.'
        );
      },
    });
  }

  private cargarDetalle(id: number): void {
    this.cargando.set(true);
    this.error.set(null);
    this.test.set(null);

    this.testService.getById(id).subscribe({
      next: (detalle) => {
        this.test.set(detalle);
        this.cargando.set(false);
      },
      error: (err) => {
        this.test.set(null);
        this.cargando.set(false);
        if (err?.status === 404) {
          this.error.set('No se ha encontrado el test solicitado.');
        } else {
          this.error.set(
            err?.error?.message ?? 'No se pudo cargar el detalle del test. Inténtalo de nuevo más tarde.'
          );
        }
      },
    });
  }
}