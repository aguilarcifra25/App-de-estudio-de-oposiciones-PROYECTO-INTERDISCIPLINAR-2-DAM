import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
    Pagina,
    Test,
    TestCreateRequest,
    TestFiltro,
    TestUpdateRequest,
} from '../interfaces/test';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root',
})
export class TestService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiUrl}/tests`;

    /**
     * Catálogo paginado de tests, con filtro opcional por etiqueta.
     */
    getAll(filtro: TestFiltro = {}): Observable<Pagina<Test>> {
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
        return this.http.get<Pagina<Test>>(this.apiUrl, { params });
    }

    /**
     * Obtiene un test por su identificador.
     */
    getById(id: number): Observable<Test> {
        return this.http.get<Test>(`${this.apiUrl}/${id}`);
    }

    /**
     * Crea un test nuevo (nombre y etiquetas).
     */
    create(payload: TestCreateRequest): Observable<Test> {
        return this.http.post<Test>(this.apiUrl, payload);
    }

    /**
     * Actualiza los datos y las etiquetas de un test.
     */
    update(id: number, payload: TestUpdateRequest): Observable<Test> {
        return this.http.put<Test>(`${this.apiUrl}/${id}`, payload);
    }

    /**
     * Borra un test. Si ya se realizó, el backend lo desactiva.
     */
    delete(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
}