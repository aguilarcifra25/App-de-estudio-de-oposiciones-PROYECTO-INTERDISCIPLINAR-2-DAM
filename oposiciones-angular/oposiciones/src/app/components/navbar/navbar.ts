import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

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
  readonly tuEspacioItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
    { label: 'Etiquetas', route: '/etiquetas' },
    { label: 'Test', route:'/test'},
    { label: 'Estadisticas', route:'/realizaciones'},
    { label: 'Preguntas', route: '/preguntas' },
    { label: 'Examen', route: '/examen/1' },
  ];
}