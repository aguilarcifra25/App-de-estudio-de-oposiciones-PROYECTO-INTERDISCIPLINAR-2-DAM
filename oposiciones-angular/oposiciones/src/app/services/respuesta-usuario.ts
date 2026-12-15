import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  RespuestaUsuario,
  RespuestaUsuarioCreateRequest,
  RespuestaUsuarioUpdateRequest,
} from '../interfaces/respuesta-usuario';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class RespuestaUsuarioService {
  private readonly http = inject(HttpClient);

  private url(realizacionId: number): string {
    return `${environment.apiUrl}/realizaciones/${realizacionId}/respuestas`;
  }

  getAll(realizacionId: number): Observable<RespuestaUsuario[]> {
    return this.http.get<RespuestaUsuario[]>(this.url(realizacionId));
  }

  create(realizacionId: number, payload: RespuestaUsuarioCreateRequest): Observable<RespuestaUsuario> {
    return this.http.post<RespuestaUsuario>(this.url(realizacionId), payload);
  }

  update(realizacionId: number, preguntaId: number, payload: RespuestaUsuarioUpdateRequest): Observable<RespuestaUsuario> {
    return this.http.put<RespuestaUsuario>(`${this.url(realizacionId)}/${preguntaId}`, payload);
  }

  delete(realizacionId: number, preguntaId: number): Observable<void> {
    return this.http.delete<void>(`${this.url(realizacionId)}/${preguntaId}`);
  }
}