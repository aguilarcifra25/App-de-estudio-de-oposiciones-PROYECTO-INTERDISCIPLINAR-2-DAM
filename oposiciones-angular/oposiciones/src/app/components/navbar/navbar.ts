import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth/login';

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
    { label: 'Etiquetas', route: '/etiquetas' },
    { label: 'Test', route: '/test' },
    { label: 'Estadisticas', route: '/realizaciones' },
    { label: 'Preguntas', route: '/preguntas' },
    { label: 'Examen', route: '/examen/1' },
  ];

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

}