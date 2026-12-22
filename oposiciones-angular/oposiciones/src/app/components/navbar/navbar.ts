import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth/login';
import { UsuarioService } from '../../services/usuario';
import { Usuario } from '../../interfaces/usuario';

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
export class Navbar implements OnInit {
  readonly iconos: Record<string, string> = {
    '/test': 'bi-clipboard-check', '/realizaciones': 'bi-bar-chart', '/historial': 'bi-clock-history',
    '/perfil': 'bi-person', '/preguntas': 'bi-question-circle', '/etiquetas': 'bi-tags', '/usuarios': 'bi-people'
  };
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly esAdmin = computed(() => this.usuarioActivo()?.rol === 'ADMIN');

  readonly tuEspacioItems = computed<NavItem[]>(() => {
    const items: NavItem[] = [
      { label: 'Tests', route: '/test' },
      { label: 'Estadísticas', route: '/realizaciones' },
      { label: 'Historial', route: '/historial' },
      { label: 'Mi perfil', route: '/perfil' },
    ];

    if (this.esAdmin()) {
      items.push(
        { label: 'Preguntas', route: '/preguntas' },
        { label: 'Etiquetas', route: '/etiquetas' }
      );
    }

    return items;
  });

  readonly gestionItems = computed<NavItem[]>(() =>
    this.esAdmin() ? [{ label: 'Usuarios', route: '/usuarios' }] : []
  );

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}