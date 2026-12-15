import { Component, inject } from '@angular/core';
import { NgbToast } from '@ng-bootstrap/ng-bootstrap';
import { NotificacionService } from '../../services/notificacion';

@Component({
  selector: 'app-notificaciones',
  standalone: true,
  imports: [NgbToast],
  templateUrl: './notificaciones.html',
  styleUrl: './notificaciones.css',
})
export class Notificaciones {
  protected readonly servicio = inject(NotificacionService);
}