import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Realizacion, RealizacionDetalle } from '../interfaces/realizacion';
import { environment } from '../../environments/environment';
import { PageResponse } from '../interfaces/page-response';

@Injectable({
  providedIn: 'root',
})
export class RealizacionService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/realizaciones`;

  getAll(page = 0, size = 10): Observable<PageResponse<Realizacion>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Realizacion>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<RealizacionDetalle> {
    return this.http.get<RealizacionDetalle>(`${this.apiUrl}/${id}`);
  }

  crear(testId: number): Observable<RealizacionDetalle> {
    return this.http.post<RealizacionDetalle>(
      `${environment.apiUrl}/tests/${testId}/realizaciones`,
      {},
    );
  }

  enviar(id: number): Observable<Realizacion> {
    return this.http.put<Realizacion>(`${this.apiUrl}/${id}/envio`, {});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}