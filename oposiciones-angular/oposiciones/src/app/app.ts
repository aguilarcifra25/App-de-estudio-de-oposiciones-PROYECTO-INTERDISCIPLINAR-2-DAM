import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { Navbar } from './components/navbar/navbar';
import { Notificaciones } from './components/notificaciones/notificaciones';
import { filter } from 'rxjs';

@Component({
  imports: [RouterOutlet, Navbar, Notificaciones],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('oposiciones');

  private readonly router = inject(Router);
  readonly mostrarNavbar = signal(true);

  constructor() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        const url = event.urlAfterRedirects;
        this.mostrarNavbar.set(!url.startsWith('/login') && !url.startsWith('/register'));
      });
  }
}
