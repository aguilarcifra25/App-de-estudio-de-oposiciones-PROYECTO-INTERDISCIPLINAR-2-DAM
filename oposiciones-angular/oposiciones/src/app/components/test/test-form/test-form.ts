import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { TestCreateRequest } from '../../../interfaces/test';
import { EtiquetaService } from '../../../services/etiquetas';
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
  private readonly etiquetaService = inject(EtiquetaService);
  private readonly router = inject(Router);

  etiquetas: Etiqueta[] = [];
  enviando = false;

  form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: ['', [Validators.maxLength(1000)]],
    etiquetaIds: [[] as number[]],
  });

  ngOnInit(): void {
    this.etiquetaService.getAll().subscribe((lista) => {
      this.etiquetas = lista;
    });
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