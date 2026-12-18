import { Component, ElementRef, inject, OnInit, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { Test } from '../../../interfaces/test';
import { EtiquetaService } from '../../../services/etiquetas';
import { TestService } from '../../../services/tests';
import { UsuarioService } from '../../../services/usuario';

@Component({
  selector: 'app-tests-page',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './tests-page.html',
  styleUrl: './tests-page.css',
})
export class TestsPage implements OnInit {
  private readonly testService = inject(TestService);
  private readonly etiquetaService = inject(EtiquetaService);

  private readonly usuarioService = inject(UsuarioService);
  readonly esAdmin = signal(false);

  readonly tests = signal<Test[]>([]);
  readonly etiquetas = signal<Etiqueta[]>([]);
  readonly etiquetaSeleccionada = signal<number | null>(null);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Estado de confirmación de borrado (HU-26)
  readonly testABorrar = signal<Test | null>(null);
  readonly borrandoId = signal<number | null>(null);
  readonly mensajeExito = signal<string | null>(null);

  ngOnInit(): void {
    this.cargarEtiquetas();
    this.cargarTests();
    this.usuarioService.getMe().subscribe({
      next: (u) => this.esAdmin.set(u.rol === 'ADMIN'),
      error: () => this.esAdmin.set(false),
    });
  }

  private cargarEtiquetas(): void {
    this.etiquetaService.getAll().subscribe({
      next: (lista) => this.etiquetas.set(lista),
      error: () => this.etiquetas.set([]),
    });
  }

  cargarTests(): void {
    this.cargando.set(true);
    this.error.set(null);

    const etiquetaId = this.etiquetaSeleccionada() ?? undefined;
    const filtro = etiquetaId !== undefined ? { etiquetaId } : undefined;

    this.testService.getAll(filtro).subscribe({
      next: (respuesta: any) => {
        const lista = Array.isArray(respuesta) ? respuesta : (respuesta?.content ?? []);
        this.tests.set(lista);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el catálogo de tests.');
        this.cargando.set(false);
      },
    });
  }

  filtrarPorEtiqueta(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value;
    this.etiquetaSeleccionada.set(valor ? Number(valor) : null);
    this.cargarTests();
  }

  obtenerNombreEtiqueta(etiqueta: Etiqueta | string): string {
    return typeof etiqueta === 'string' ? etiqueta : etiqueta.nombre;
  }

  obtenerColorEtiqueta(etiqueta: Etiqueta | string): string | null {
    return typeof etiqueta === 'string' ? null : (etiqueta.color ?? null);
  }

  // --- HU-26: Confirmación de borrado ---

  abrirConfirmacionBorrar(test: Test): void {
    this.mensajeExito.set(null);
    this.testABorrar.set(test);
  }

  cancelarBorrar(): void {
    if (this.borrandoId() !== null) {
      return;
    }
    this.testABorrar.set(null);
  }

  confirmarBorrar(): void {
    const test = this.testABorrar();
    if (!test || this.borrandoId() !== null) {
      return;
    }

    this.borrandoId.set(test.id);
    this.mensajeExito.set(null);

    this.testService.delete(test.id).subscribe({
      next: () => {
        this.borrandoId.set(null);
        this.testABorrar.set(null);
        this.mensajeExito.set('Operación realizada.');
        this.cargarTests();
      },
      error: () => {
        // El interceptor de errores ya muestra el único aviso con el "detail" de la API.
        this.borrandoId.set(null);
        this.testABorrar.set(null);
      },
    });
  }
}