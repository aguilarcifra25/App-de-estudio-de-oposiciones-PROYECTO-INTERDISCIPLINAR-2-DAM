import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { TestCreateRequest } from '../../../interfaces/test';
import { TestService } from '../../../services/tests';

@Component({
  selector: 'app-test-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './test-form.html',
})
export class TestForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly testService = inject(TestService);
  private readonly router = inject(Router);

  etiquetas: Etiqueta[] = [];
  enviando = false;

  form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: ['', [Validators.maxLength(1000)]],
    etiquetaIds: [[] as number[]],
  });

  // Lista temporal mientras el servicio de etiquetas no esté listo
  private readonly etiquetasFallback: Etiqueta[] = [
    { id: 1, nombre: 'Constitución', color: 'rgb(220, 53, 69)' },
    { id: 2, nombre: 'Derecho Administrativo', color: 'rgb(13, 110, 253)' },
    { id: 3, nombre: 'Informática Básica', color: 'rgb(25, 135, 84)' },
    { id: 4, nombre: 'Psicotécnicos', color: 'rgb(255, 193, 7)' },
  ];

  ngOnInit(): void {
    this.etiquetas = this.etiquetasFallback;
  }

  onSubmit(): void {
    if (this.form.invalid || this.enviando) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando = true;
    const raw = this.form.getRawValue();

    const payload: TestCreateRequest = {
      nombre: raw.nombre!.trim(),
      descripcion: raw.descripcion?.trim() || undefined,
      etiquetaIds: raw.etiquetaIds ?? [],
    };

    this.testService.create(payload).subscribe({
      next: () => {
        this.enviando = false;
        this.router.navigate(['/test']);
      },
      error: () => {
        this.enviando = false;
      },
    });
  }
}