import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PageResponse } from '../interfaces/page-response'; // Ajusta la ruta si es necesario
import {
  EtiquetaNotaMedia,
  Test,
  TestCreateRequest,
  TestDetalle,
  TestFiltro,
  TestUpdateRequest,
  SimulacroCreateRequest
} from '../interfaces/test';

@Injectable({
  providedIn: 'root',
})
export class TestService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/tests`;

  getAll(filtro: TestFiltro = {}): Observable<PageResponse<Test>> {
    let params = new HttpParams();
    if (filtro.etiquetaId !== undefined) {
      params = params.set('etiquetaId', filtro.etiquetaId);
    }
    if (filtro.page !== undefined) {
      params = params.set('page', filtro.page);
    }
    if (filtro.size !== undefined) {
      params = params.set('size', filtro.size);
    }
    return this.http.get<PageResponse<Test>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<TestDetalle> {
    return this.http.get<TestDetalle>(`${this.apiUrl}/${id}`);
  }

  create(payload: TestCreateRequest): Observable<Test> {
    return this.http.post<Test>(this.apiUrl, payload);
  }

  update(id: number, payload: TestUpdateRequest): Observable<Test> {
    return this.http.put<Test>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getNotasMediasPorEtiqueta(): Observable<EtiquetaNotaMedia[]>{
    return this.http.get<EtiquetaNotaMedia[]>(`${environment.apiUrl}/estadisticas/etiquetas`);
  }

  crearSimulacro(payload: SimulacroCreateRequest): Observable<Test> {
      return this.http.post<Test>(`${this.apiUrl}/simulacro`, payload);
  }
}