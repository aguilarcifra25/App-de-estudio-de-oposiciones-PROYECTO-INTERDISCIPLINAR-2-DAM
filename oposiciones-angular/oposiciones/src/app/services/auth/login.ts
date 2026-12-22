import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { Usuario } from '../../interfaces/usuario';

export interface LoginRequest {
    email: string;
    password: string;
}

export interface LoginResponse {

    accessToken: string;

}

export interface RegisterRequest {
    nombre: string;
    email: string;
    password: string;
}

@Injectable({
    providedIn: 'root',
})
export class AuthService {
    private readonly http = inject(HttpClient);
    private readonly router = inject(Router);
    private readonly apiUrl = `${environment.apiUrl}/auth`;
    private readonly TOKEN_KEY = 'jwt_token';

    readonly isAuthenticated = signal<boolean>(this.hasToken());

    login(credentials: LoginRequest, recordar = false): Observable<LoginResponse> {
        return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
            tap((response) => {
                const token = response.accessToken;
                if (token) {
                    this.saveToken(token, recordar);
                    this.isAuthenticated.set(true);
                }
            })
        );
    }

    logout(): void {
        localStorage.removeItem(this.TOKEN_KEY);
        sessionStorage.removeItem(this.TOKEN_KEY);
        this.isAuthenticated.set(false);
        this.router.navigate(['/login']);
    }

    getToken(): string | null {
        return localStorage.getItem(this.TOKEN_KEY) ?? sessionStorage.getItem(this.TOKEN_KEY);
    }

    private saveToken(token: string, recordar: boolean): void {
        localStorage.removeItem(this.TOKEN_KEY);
        sessionStorage.removeItem(this.TOKEN_KEY);
        if (recordar) {
            localStorage.setItem(this.TOKEN_KEY, token);
        } else {
            sessionStorage.setItem(this.TOKEN_KEY, token);
        }
    }

    private hasToken(): boolean {
        return !!this.getToken();
    }

    register(payload: RegisterRequest): Observable<Usuario> {
        return this.http.post<Usuario>(`${environment.apiUrl}/register`, payload);
    }
}