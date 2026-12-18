import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UsuarioService } from '../../../services/usuario';
import { Usuario } from '../../../interfaces/usuario';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { CambiarPassword } from '../cambiar-password';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, PanelEstadisticasPage, CambiarPassword],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Como el backend no devuelve la contraseña por seguridad,
  // mostramos el primer carácter si existe (o '*' por defecto) seguido de asteriscos.
  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });
  }

  abrirModalPassword(): void {
    this.mostrarModalPassword.set(true);
  }

  cerrarModalPassword(): void {
    this.mostrarModalPassword.set(false);
  }
}