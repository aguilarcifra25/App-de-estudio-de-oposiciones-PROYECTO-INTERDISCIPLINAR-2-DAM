import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TestDetalle, TestUpdateRequest } from '../../../interfaces/test';
import { ApiError } from '../../../interfaces/problem-detail';
import { NotificacionService } from '../../../services/notificacion';
import { TestService } from '../../../services/tests';
import { TestForm, TestFormValue } from '../test-form/test-form';

@Component({
  selector: 'app-test-edit-page',
  standalone: true,
  imports: [RouterLink, TestForm],
  templateUrl: './test-edit-page.html',
  styleUrl: './test-edit-page.css',
})
export class TestEditPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly testService = inject(TestService);
  private readonly notificaciones = inject(NotificacionService);

  readonly id = Number(this.route.snapshot.paramMap.get('id'));

  readonly test = signal<TestDetalle | null>(null);
  readonly cargando = signal(true);
  readonly errorCarga = signal<string | null>(null);
  readonly enviando = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  readonly valorInicial = computed<TestFormValue | null>(() => {
    const detalle = this.test();
    if (!detalle) {
      return null;
    }
    return {
      nombre: detalle.nombre,
      descripcion: detalle.descripcion ?? '',
      etiquetaIds: detalle.etiquetas?.map((e) => e.id) ?? [],
    };
  });

  constructor() {
    if (!Number.isInteger(this.id) || this.id <= 0) {
      this.cargando.set(false);
      this.errorCarga.set('El identificador del test no es válido.');
      return;
    }

    this.testService.getById(this.id).subscribe({
      next: (detalle) => {
        this.test.set(detalle);
        this.cargando.set(false);
      },
      error: (err: ApiError | { status?: number; message?: string }) => {
        this.cargando.set(false);
        if ('status' in err && err.status === 404) {
          this.errorCarga.set('No se ha encontrado el test solicitado.');
        } else if ('mensaje' in err && err.mensaje) {
          this.errorCarga.set(err.mensaje);
        } else {
          this.errorCarga.set('No se pudo cargar el test para editar.');
        }
      },
    });
  }

  guardarCambios(valor: TestFormValue): void {
    this.errorGeneral.set(null);
    this.enviando.set(true);

    const payload: TestUpdateRequest = {
      nombre: valor.nombre.trim(),
      descripcion: valor.descripcion?.trim() || null,
      etiquetaIds: valor.etiquetaIds,
    };

    this.testService.update(this.id, payload).subscribe({
      next: () => {
        this.enviando.set(false);
        this.notificaciones.exito('Test actualizado', 'Los cambios se han guardado.');
        this.router.navigate(['/test', this.id]);
      },
      error: (err: ApiError | { mensaje?: string }) => {
        this.enviando.set(false);
        this.errorGeneral.set(
          err?.mensaje ?? 'No se pudieron guardar los cambios. Inténtalo de nuevo.'
        );
      },
    });
  }
}