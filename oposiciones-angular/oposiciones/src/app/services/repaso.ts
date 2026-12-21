import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PreguntaRepaso } from '../interfaces/repaso';

@Injectable({
  providedIn: 'root',
})
export class RepasoService {
  private readonly http = inject(HttpClient);

  obtener(realizacionId: number): Observable<PreguntaRepaso[]> {
    return this.http.get<PreguntaRepaso[]>(
      `${environment.apiUrl}/realizaciones/${realizacionId}/repaso`,
    );
  }
}