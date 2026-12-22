import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
    PerfilUpdateRequest,
    PerfilUpdateResponse,
    CambiarPasswordRequest,
    Usuario,
    UsuarioCreateRequest,
    UsuarioUpdateRequest,
} from '../interfaces/usuario';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root',
})
export class UsuarioService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiUrl}/usuarios`;

    getAll(soloActivos?: boolean): Observable<Usuario[]> {
        let params = new HttpParams();
        if (soloActivos !== undefined) {
            params = params.set('activo', soloActivos);
        }
        return this.http.get<Usuario[]>(this.apiUrl, { params });
    }

    getById(id: number): Observable<Usuario> {
        return this.http.get<Usuario>(`${this.apiUrl}/${id}`);
    }

    create(payload: UsuarioCreateRequest): Observable<Usuario> {
        return this.http.post<Usuario>(this.apiUrl, payload);
    }

    update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {
        return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);
    }

    toggleActivo(id: number, activo: boolean): Observable<Usuario> {
        return this.http.patch<Usuario>(`${this.apiUrl}/${id}/estado`, { activo });
    }

    getMe(): Observable<Usuario> {
        return this.http.get<Usuario>(`${this.apiUrl}/me`);
    }

    updateMe(payload: PerfilUpdateRequest): Observable<PerfilUpdateResponse> {
        return this.http.put<PerfilUpdateResponse>(`${this.apiUrl}/me`, payload);
    }

    cambiarPassword(payload: CambiarPasswordRequest): Observable<void> {
        return this.http.patch<void>(`${this.apiUrl}/me/password`, payload);
    }

    deleteMe(): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/me`);
    }

    delete(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
}