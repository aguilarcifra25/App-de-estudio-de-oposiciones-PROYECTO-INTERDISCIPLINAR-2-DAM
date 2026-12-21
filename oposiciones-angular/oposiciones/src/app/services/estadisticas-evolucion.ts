import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { EvolucionNota } from '../interfaces/evolucion-nota';

@Injectable({
  providedIn: 'root',
})
export class EstadisticasEvolucionService {
  private readonly http = inject(HttpClient);

  getEvolucion(): Observable<EvolucionNota[]> {
    return this.http.get<EvolucionNota[]>(
      `${environment.apiUrl}/estadisticas/evolucion`,
    );
  }
}