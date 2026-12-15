import { Injectable, signal } from '@angular/core';

export type TipoNotificacion = 'error' | 'aviso' | 'exito';

export interface Notificacion {
  id: number;
  tipo: TipoNotificacion;
  titulo: string;
  mensaje: string;
}

@Injectable({
  providedIn: 'root',
})
export class NotificacionService {
  private siguienteId = 1;
  private readonly _notificaciones = signal<Notificacion[]>([]);

  readonly notificaciones = this._notificaciones.asReadonly();

  error(titulo: string, mensaje: string): void {
    this.mostrar('error', titulo, mensaje);
  }

  aviso(titulo: string, mensaje: string): void {
    this.mostrar('aviso', titulo, mensaje);
  }

  exito(titulo: string, mensaje: string): void {
    this.mostrar('exito', titulo, mensaje);
  }

  cerrar(id: number): void {
    this._notificaciones.update((lista) => lista.filter((n) => n.id !== id));
  }

  private mostrar(tipo: TipoNotificacion, titulo: string, mensaje: string): void {
    const repetida = this._notificaciones().some((n) => n.titulo === titulo && n.mensaje === mensaje);
    if (repetida) return;

    const id = this.siguienteId++;
    this._notificaciones.update((lista) => [...lista, { id, tipo, titulo, mensaje }]);
  }
}