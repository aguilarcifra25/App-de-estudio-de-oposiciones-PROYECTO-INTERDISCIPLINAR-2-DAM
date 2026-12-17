import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ApiError, ProblemDetail } from '../interfaces/problem-detail';
import { NotificacionService } from '../services/notificacion';

export const SIN_AVISO_ERROR = new HttpContextToken<boolean>(() => false);

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificaciones = inject(NotificacionService);

  return next(req).pipe(
    catchError((err: unknown) => {
      if (!(err instanceof HttpErrorResponse)) {
        return throwError(() => err);
      }

      const apiError = aApiError(err);

      if (!req.context.get(SIN_AVISO_ERROR)) {
        notificaciones.error(apiError.titulo, apiError.mensaje);
      }

      return throwError(() => apiError);
    }),
  );
};

function aApiError(err: HttpErrorResponse): ApiError {
  if (err.status === 0) {
    return {
      status: 0,
      titulo: 'Sin conexión',
      mensaje: 'No se ha podido conectar con el servidor. Inténtalo de nuevo en unos segundos.',
      errores: [],
    };
  }

  const problem = esProblemDetail(err.error) ? err.error : null;

  return {
    status: err.status,
    titulo: problem?.title ?? tituloPorDefecto(err.status),
    mensaje: problem?.detail ?? mensajePorDefecto(err.status),
    errores: problem?.errores ?? [],
  };
}

function esProblemDetail(body: unknown): body is ProblemDetail {
  return typeof body === 'object' && body !== null && ('detail' in body || 'title' in body);
}

function tituloPorDefecto(status: number): string {
  switch (status) {
    case 400: return 'Datos no válidos';
    case 401: return 'Sesión no iniciada';
    case 403: return 'Acceso denegado';
    case 404: return 'No encontrado';
    case 409: return 'Conflicto';
    default: return status >= 500 ? 'Error del servidor' : 'Error';
  }
}

function mensajePorDefecto(status: number): string {
  switch (status) {
    case 401: return 'Tienes que iniciar sesión para continuar.';
    case 403: return 'No tienes permiso para realizar esta operación.';
    case 404: return 'El recurso solicitado no existe.';
    default:
      return status >= 500
        ? 'Ha ocurrido un error inesperado en el servidor.'
        : 'No se ha podido completar la operación.';
  }
}