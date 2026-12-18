En la siguiente issue me ocupare de la separacion de roles. El sistema es el siguiente. La página de etiquetas y banco de preguntas solo debe verla el admin. La vista actual de usuarios debe ser solo para el administrador, y debe existir otra para el usuario estandar, que tenga dentro la pestaña actual de estadisticas.

Para implementar la separación de roles en tu proyecto (OpoBase), debemos abordar tanto la seguridad en las rutas y vistas de Angular como la protección de endpoints en Spring Boot.

Aquí tienes el plan de acción y el código necesario adaptado a tu estructura actual.

1. Servicio de Autenticación y Roles (AuthService / UsuarioService)
Como tu UsuarioPage ya consulta GET /usuarios/me para obtener el usuario autenticado (con su propiedad rol: 'ADMIN' | 'USER'), lo más limpio es centralizar el usuario actual en un servicio con Signals para que tanto los guards como la barra de navegación reaccionen automáticamente.

Crea o amplía tu auth.service.ts (o añádelo en UsuarioService si aún no tienes AuthService):

TypeScript
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Usuario } from '../interfaces/usuario';
import { UsuarioService } from './usuario.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly usuarioService = inject(UsuarioService);

  // Estado global del usuario logueado
  readonly usuarioActual = signal<Usuario | null>(null);
  readonly rol = computed(() => this.usuarioActual()?.rol ?? null);
  readonly esAdmin = computed(() => this.rol() === 'ADMIN');
  readonly esUser = computed(() => this.rol() === 'USER');

  cargarSesion(): Observable<Usuario> {
    return this.usuarioService.getMe().pipe(
      tap((u) => this.usuarioActual.set(u))
    );
  }
}
2. Guards de Ruta en Angular
Crea un guard funcional (role.guard.ts) para proteger las rutas según el rol del usuario:

TypeScript
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map, catchError, of } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { RolUsuario } from '../interfaces/usuario';

export const roleGuard = (rolesPermitidos: RolUsuario[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    const usuario = authService.usuarioActual();
    if (usuario) {
      if (rolesPermitidos.includes(usuario.rol)) return true;
      return router.createUrlTree([usuario.rol === 'ADMIN' ? '/usuarios' : '/perfil']);
    }

    // Si se recargó la página, intentamos recuperar la sesión con /usuarios/me
    return authService.cargarSesion().pipe(
      map((u) => {
        if (rolesPermitidos.includes(u.rol)) return true;
        return router.createUrlTree([u.rol === 'ADMIN' ? '/usuarios' : '/perfil']);
      }),
      catchError(() => of(router.createUrlTree(['/login'])))
    );
  };
};
3. Configuración de Rutas (app.routes.ts)
Actualiza tu app.routes.ts aplicando el roleGuard a:

Solo ADMIN: usuarios, etiquetas, etiquetas/nueva, preguntas, preguntas/nueva, preguntas/:id, preguntas/:id/editar.

Solo USER (usuario estándar): la nueva vista de perfil/panel de usuario (por ejemplo /perfil o /mi-panel), que contendrá la pestaña de estadísticas (PanelEstadisticasPage).

TypeScript
import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';
import { UsuarioPerfilPage } from './components/usuario/usuario-perfil-page/usuario-perfil-page';
import { roleGuard } from './guards/role.guard';

export const routes: Routes = [
  // Rutas exclusivas de ADMIN
  {
    path: 'usuarios',
    component: UsuarioPage,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas',
    component: EtiquetaPage,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas/nueva',
    component: NuevaEtiquetaComponent,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'preguntas/nueva',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
  },
  {
    path: 'preguntas/:id/editar',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),
  },
  {
    path: 'preguntas/:id',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),
  },
  {
    path: 'preguntas',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
  },

  // Vista para usuario estándar (incluye pestaña de estadísticas)
  {
    path: 'perfil',
    component: UsuarioPerfilPage,
    canActivate: [roleGuard(['USER', 'ADMIN'])],
  },

  // Rutas compartidas / tests
  { path: 'test', component: TestsPage },
  { path: 'test/nuevo', component: TestForm },
  { path: 'test/:id', component: TestDetailPage },
  { path: 'realizaciones', component: PanelEstadisticasPage },
  { path: 'examen/:testId', component: ExamenPage },

  { path: '', redirectTo: 'perfil', pathMatch: 'full' },
  { path: '**', redirectTo: 'perfil' },
];
(Nota: en tu app.routes.ts anterior tenías duplicado { path: 'test/nuevo', component: TestForm }, aquí ya está limpio).

4. Nueva vista para el Usuario Estándar (usuario-perfil-page)
Crea el componente UsuarioPerfilPage reutilizando tu PanelEstadisticasPage dentro de una pestaña con Bootstrap 5.

usuario-perfil-page.ts

TypeScript
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../services/auth.service';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, PanelEstadisticasPage],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly authService = inject(AuthService);

  readonly usuario = this.authService.usuarioActual;
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');

  ngOnInit(): void {
    if (!this.usuario()) {
      this.authService.cargarSesion().subscribe();
    }
  }
}
usuario-perfil-page.html

HTML
<div class="container py-4">
  <!-- Cabecera del perfil -->
  <div class="d-flex align-items-center gap-3 mb-4">
    <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"
         style="width: 52px; height: 52px;">
      {{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}
    </div>
    <div>
      <h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>
      <p class="text-secondary small mb-0">{{ usuario()?.email }}</p>
    </div>
  </div>

  <!-- Pestañas -->
  <ul class="nav nav-tabs mb-4">
    <li class="nav-item">
      <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"
              (click)="pestanaActiva.set('ESTADISTICAS')">
        Estadísticas
      </button>
    </li>
    <li class="nav-item">
      <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"
              (click)="pestanaActiva.set('DATOS')">
        Mis datos
      </button>
    </li>
  </ul>

  <!-- Contenido de pestañas -->
  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-4">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
        </div>
      </div>
    </div>
  }
</div>
(Asegúrate de que el selector de PanelEstadisticasPage sea app-panel-estadisticas-page; si se llama distinto en su .ts, ajusta la etiqueta en el HTML).

5. Ocultar enlaces en el menú de navegación y proteger Spring Boot
En tu navbar/sidebar de Angular: envuelve los enlaces de Usuarios, Etiquetas y Banco de preguntas con @if (authService.esAdmin()) { ... }, y muestra el enlace a Mi perfil (/perfil) para el usuario estándar.

En Spring Boot (UsuarioController, EtiquetaController, etc.): no confíes solo en ocultar rutas en Angular. Asegura los endpoints con @PreAuthorize("hasRole('ADMIN')") en GET /usuarios, GET /usuarios/{id} y en los controladores de etiquetas y banco de preguntas (siempre manteniendo GET /usuarios/me accesible para cualquier usuario autenticado).

¿Quieres que revisemos también cómo proteger las rutas en tu SecurityConfig de Spring Boot o cómo quedó el selector de PanelEstadisticasPage?

Antes de mandarme tocar archivos, dime aquello que necesitas conocer. Ahora mismo centrate en Angular.

Antes de tocar ningún archivo en Angular, necesito confirmarte estos puntos clave para no asumir nada y hacerlo encajar exacto con tu proyecto:

Valores exactos del campo rol:

En la interfaz Usuario (src/app/interfaces/usuario.ts), ¿cómo llega exactamente el rol desde GET /usuarios/me? (por ejemplo: 'ADMIN' | 'USER', 'ROLE_ADMIN' | 'ROLE_USER', un array roles: string[], etc.).

Qué devuelve authService.login(...):

¿El login devuelve solo { token } (y luego hay que llamar a GET /usuarios/me para saber el rol) o también incluye el objeto usuario / rol en la respuesta?

Además, si puedes confirmarme si ya tienes creado el authGuard actual (src/app/guards/auth.guard.ts) y qué hace exactamente.

Ruta y redirección por defecto para cada rol:

Cuando un ADMIN inicia sesión o entra a /, ¿a qué ruta quieres que vaya (/usuarios)?

Cuando un USER estándar inicia sesión o entra a /, ¿quieres que vaya a su nueva vista de perfil (por ejemplo /perfil o /mi-perfil) o a /test?

Y si un USER intenta entrar por URL a /etiquetas, /preguntas o /usuarios, ¿lo redirigimos silenciosamente a su página de inicio o prefieres mostrar un aviso con <app-notificaciones>?

Navbar (navbar.ts / navbar.html):

En el navbar.ts actual tienes tuEspacioItems (Resumen, Temario, Tests, Etiquetas) y gestionItems (Usuarios). ¿Qué enlaces exactos debe ver el USER y cuáles el ADMIN? (y si Banco de preguntas /preguntas ya tiene enlace en tu navbar.html actual o hay que añadirlo solo para ADMIN).

Reutilización de PanelEstadisticasPage en la vista del usuario estándar:

En tu app.routes.ts, la ruta 'realizaciones' carga PanelEstadisticasPage. ¿Me confirmas el selector de ese componente en su .ts y si necesita algún @Input() o carga las estadísticas del usuario logueado por su cuenta?

Además, ¿quieres mantener la ruta /realizaciones accesible directamente o que las estadísticas vivan únicamente dentro de la pestaña de la nueva vista de usuario estándar?

Rutas de test y examen:

¿Las rutas /test, /test/nuevo, /test/:id y /examen/:testId son accesibles para ambos roles (ADMIN y USER), o alguna (como /test/nuevo) también es solo para ADMIN?

Con que me confirmes estos puntos (o me pegues usuario.ts, auth.guard.ts y el encabezado .ts de PanelEstadisticasPage), te paso los cambios exactos listos para aplicar.

Creo que deberias tener parte de la informacion de otras conversacion de este cuaderno. Consultalas, analiza sus datos y vuelve a pedir aquello que falta.

He revisado las conversaciones del cuaderno y ya tengo gran parte del contexto resuelto.

Lo que ya sé gracias al cuaderno
Rol del usuario: En navbar.html se comprueba usuarioActivo()?.rol === 'ADMIN' ? 'Administradora' : 'Opositor', así que el rol se obtiene con usuarioService.getMe() y el valor para administrador es 'ADMIN'.

Autenticación y JWT: AuthService (src/app/services/auth.service.ts) hace POST a ${environment.apiUrl}/auth/login, guarda el token en localStorage o sessionStorage bajo la clave 'jwt_token', y solo espera { token: string } (no el objeto usuario).

Rutas actuales (app.routes.ts): Todas las rutas protegidas ya usan authGuard (src/app/guards/auth.guard.ts). Actualmente / y ** redirigen a 'usuarios'. Las rutas existentes son:

Pública: login (LoginPage)

Administración / gestión: usuarios (UsuarioPage), etiquetas (EtiquetaPage), etiquetas/nueva (NuevaEtiquetaComponent), preguntas, preguntas/nueva, preguntas/:id, preguntas/:id/editar

Otras: test, test/nuevo, test/:id, realizaciones (PanelEstadisticasPage), examen/:testId (ExamenPage)

Navbar actual (navbar.ts y navbar.html): Carga el usuario activo con usuarioService.getMe(), y mantiene dos bloques:

tuEspacioItems: Resumen (/resumen), Temario (/temario), Tests (/tests), Etiquetas (/etiquetas)

gestionItems: Usuarios (/usuarios)

Lo que todavía me falta confirmar
Valor exacto del rol de usuario estándar: ¿En el backend/interfaz Usuario el valor que no es 'ADMIN' es exactamente 'USER' (o algún otro como 'OPOSITOR' / 'ESTANDAR')?

Selector y comportamiento de PanelEstadisticasPage: En el cuaderno no aparece su .ts. ¿Me confirmas su selector (ej. app-panel-estadisticas-page) y si carga los datos por su cuenta o necesita algún @Input()? Además, ¿mantenemos la ruta /realizaciones accesible o las estadísticas pasan a estar solo dentro de la nueva vista de usuario?

Redirecciones según rol:

Cuando un usuario estándar entra a / o inicia sesión, ¿a qué ruta lo mandamos (por ejemplo /perfil, /mi-espacio o /test)?

Si un usuario estándar intenta entrar por URL a /etiquetas, /preguntas o /usuarios, ¿lo redirigimos silenciosamente a su página de inicio?

Distribución del menú (Navbar):

En el navbar.ts actual no aparece Banco de preguntas (/preguntas). ¿Lo añadimos en tuEspacioItems o gestionItems solo para ADMIN?

¿Qué enlaces exactos debe ver el usuario estándar (por ejemplo Mi perfil + Tests, y quitar Etiquetas y Usuarios)?

Rutas de test y examen: ¿/test, /test/nuevo, /test/:id y /examen/:testId siguen siendo accesibles para ambos roles, o /test/nuevo también debe ser solo para ADMIN?

Con estos 5 detalles concretos ya te puedo dar los cambios exactos listos para aplicar en Angular.

En el backend hay solo ADMIN y USER. El panel de estadisticas ahora mismo no se actualiza de forma dinámica y está vacio. Al entrar el usuario estandar ira a test, su perfil sera accesible desde el boton inferior del navbar. EL banco de preguntas es lo que el navbar conoce como Preguntas. La creacion de test sera de momento solo de ADMIN, la visualizacion de Tests si sera accesible para un usuario estandar. Los examenes de un test tambien debe ser accesibles para un usuario estandar, ya que tendra que hacerlos.

Con todo confirmado, aquí tienes los cambios exactos en Angular para separar los roles (ADMIN y USER) de forma limpia, sin tocar el backend todavía y respetando la estructura actual de tu proyecto.

1. Crear el roleGuard (src/app/guards/role.guard.ts)
Este guard comprueba el rol del usuario actual usando usuarioService.getMe(). Si no tiene permiso, redirige a /usuarios si es ADMIN o a /test si es USER.

TypeScript
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { UsuarioService } from '../services/usuario.service';

export const roleGuard = (rolesPermitidos: Array<'ADMIN' | 'USER'>): CanActivateFn => {
  return () => {
    const usuarioService = inject(UsuarioService);
    const router = inject(Router);

    return usuarioService.getMe().pipe(
      map((usuario) => {
        if (rolesPermitidos.includes(usuario.rol)) {
          return true;
        }
        return router.createUrlTree([usuario.rol === 'ADMIN' ? '/usuarios' : '/test']);
      }),
      catchError(() => of(router.createUrlTree(['/login'])))
    );
  };
};
(Si prefieres no hacer una petición a /usuarios/me en cada cambio de ruta, más adelante puedes cachear el usuario en un signal dentro de AuthService o UsuarioService.)

2. Actualizar app.routes.ts
Aplicamos la separación exacta que me indicaste:

Solo ADMIN: /usuarios, /etiquetas, /etiquetas/nueva, /preguntas, /preguntas/nueva, /preguntas/:id, /preguntas/:id/editar y /test/nuevo.

Ambos (ADMIN y USER): /test, /test/:id, /examen/:testId, /perfil (la nueva vista de usuario estándar con la pestaña de estadísticas) y /realizaciones.

Eliminamos la ruta duplicada de test/nuevo que estaba en el archivo original.

La ruta por defecto '' y '**' apuntan a 'test' (así el USER entra directo a sus tests, y si un ADMIN entra a '/' también puede navegar desde el navbar).

TypeScript
import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';
import { UsuarioPerfilPage } from './components/usuario/usuario-perfil-page/usuario-perfil-page';
import { roleGuard } from './guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'test', pathMatch: 'full' },

  // Solo ADMIN
  {
    path: 'usuarios',
    component: UsuarioPage,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas',
    component: EtiquetaPage,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas/nueva',
    component: NuevaEtiquetaComponent,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'test/nuevo',
    component: TestForm,
    canActivate: [roleGuard(['ADMIN'])],
  },
  {
    path: 'preguntas/nueva',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
  },
  {
    path: 'preguntas/:id/editar',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),
  },
  {
    path: 'preguntas/:id',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),
  },
  {
    path: 'preguntas',
    canActivate: [roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
  },

  // Accesibles para ADMIN y USER
  { path: 'test', component: TestsPage },
  { path: 'test/:id', component: TestDetailPage },
  { path: 'examen/:testId', component: ExamenPage },
  { path: 'realizaciones', component: PanelEstadisticasPage },
  { path: 'perfil', component: UsuarioPerfilPage },

  { path: '**', redirectTo: 'test' },
];
(Si tienes ya un authGuard en tu proyecto, mantenlo delante de roleGuard, por ejemplo: canActivate: [authGuard, roleGuard(['ADMIN'])].)

3. Nueva vista para el usuario estándar (usuario-perfil-page)
Esta vista se abre al pulsar el botón inferior del perfil en el navbar y contiene la pestaña de Estadísticas reutilizando <app-panel-estadisticas-page />.

src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.ts

TypeScript
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, PanelEstadisticasPage],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });
  }
}
src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.html

HTML
<div class="container py-4">
  <div class="d-flex align-items-center gap-3 mb-4">
    <div
      class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"
      style="width: 52px; height: 52px;"
    >
      {{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}
    </div>
    <div>
      <h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>
      <p class="text-secondary small mb-0">{{ usuario()?.email }}</p>
    </div>
  </div>

  <ul class="nav nav-tabs mb-4">
    <li class="nav-item">
      <button
        type="button"
        class="nav-link"
        [class.active]="pestanaActiva() === 'ESTADISTICAS'"
        (click)="pestanaActiva.set('ESTADISTICAS')"
      >
        Estadísticas
      </button>
    </li>
    <li class="nav-item">
      <button
        type="button"
        class="nav-link"
        [class.active]="pestanaActiva() === 'DATOS'"
        (click)="pestanaActiva.set('DATOS')"
      >
        Mis datos
      </button>
    </li>
  </ul>

  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-4">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
        </div>
      </div>
    </div>
  }
</div>
(Nota: verifica en el archivo .ts de PanelEstadisticasPage que su selector sea exactamente app-panel-estadisticas-page.)

4. Actualizar navbar.ts y navbar.html
Filtramos los enlaces usando esAdmin() (un computed basado en usuarioActivo()).

En el USER ocultamos Preguntas, Etiquetas y la sección Gestión (Usuarios).

Convertimos el bloque inferior del perfil en un enlace (routerLink="/perfil") para que el usuario estándar acceda a su nueva vista desde ahí.

navbar.ts (cambios clave):

TypeScript
  readonly esAdmin = computed(() => this.usuarioActivo()?.rol === 'ADMIN');

  readonly tuEspacioItems = computed<NavItem[]>(() => {
    const items: NavItem[] = [
      { label: 'Tests', route: '/test' },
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
navbar.html (cambios clave):

Cambia tuEspacioItems por tuEspacioItems() y gestionItems por gestionItems() en los @for.

Envuelve el bloque de Gestión con @if (esAdmin()) { ... } para no mostrar el título vacío al usuario estándar.

En el bloque inferior del perfil, cambia el <div> contenedor por un <a routerLink="/perfil" ...>:

HTML
    <a
      routerLink="/perfil"
      class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white text-decoration-none"
    >
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Administradora' : 'Opositor' }}
        </div>
      </div>
    </a>
5. Detalle en TestsPage
Como los usuarios estándar sí pueden ver /test pero solo ADMIN puede ir a /test/nuevo, en la plantilla de TestsPage envuelve el botón de "Nuevo test" (o "Crear test") con @if (esAdmin()) para ocultárselo al USER.

Si quieres, cuando termines de probar esto en Angular podemos pasar a proteger esos mismos endpoints (POST /tests, etiquetas, preguntas, usuarios) en tu SecurityConfig de Spring Boot.

Ten en cuenta como es mi app routes actualmente import { Routes } from '@angular/router';

import { authGuard } from './guards/auth.guard';

import { LoginPage } from './components/auth/login-page/login-page';

import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';

import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';

import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';

import { TestsPage } from './components/test/tests-page/tests-page';

import { TestForm } from './components/test/test-form/test-form';

import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';

import { ExamenPage } from './components/realizaciones/examen-page/examen-page';

import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';



export const routes: Routes = [

{ path: 'login', component: LoginPage },

{ path: '', redirectTo: 'usuarios', pathMatch: 'full' },

{

path: 'usuarios',

component: UsuarioPage,

canActivate: [authGuard],

},

{

path: 'etiquetas',

component: EtiquetaPage,

canActivate: [authGuard],

},

{

path: 'etiquetas/nueva',

component: NuevaEtiquetaComponent,

canActivate: [authGuard],

},

{

path: 'test',

component: TestsPage,

canActivate: [authGuard],

},

{

path: 'test/nuevo',

component: TestForm,

canActivate: [authGuard],

},

{

path: 'test/:id/preguntas/anadir',

canActivate: [authGuard],

loadComponent: () =>

import('./components/test/test-preguntas-add-page/test-preguntas-add-page').then(

(m) => m.TestPreguntasAddPage,

),

},

{

path: 'test/:id/preguntas',

canActivate: [authGuard],

loadComponent: () =>

import('./components/test/test-preguntas-page/test-preguntas-page').then(

(m) => m.TestPreguntasPage,

),

},

{

path: 'test/:id/editar',

canActivate: [authGuard],

loadComponent: () =>

import('./components/test/test-edit-page/test-edit-page').then((m) => m.TestEditPage),

},

{

path: 'test/:id',

component: TestDetailPage,

canActivate: [authGuard],

},

{

path: 'realizaciones',

component: PanelEstadisticasPage,

canActivate: [authGuard],

},

{

path: 'examen/:testId',

component: ExamenPage,

canActivate: [authGuard],

},

{

path: 'preguntas/nueva',

canActivate: [authGuard],

loadComponent: () =>

import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),

},

{

path: 'preguntas/:id/editar',

canActivate: [authGuard],

loadComponent: () =>

import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),

},

{

path: 'preguntas/:id',

canActivate: [authGuard],

loadComponent: () =>

import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),

},

{

path: 'preguntas',

canActivate: [authGuard],

loadComponent: () =>

import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),

},

{

path: 'register',

loadComponent: () =>

import('./components/auth/register-page/register-page').then((m) => m.RegisterPage),

},

{ path: '**', redirectTo: 'usuarios' },

];

Aquí tienes tu app.routes.ts actualizado respetando todas tus rutas actuales (login, register, las rutas de test/:id/preguntas, test/:id/preguntas/anadir, test/:id/editar, etc.), manteniendo authGuard delante de roleGuard y separando exactamente ADMIN y USER:

Públicas: login, register.

Solo ADMIN: usuarios, etiquetas, etiquetas/nueva, test/nuevo, test/:id/preguntas/anadir, test/:id/preguntas, test/:id/editar, preguntas, preguntas/nueva, preguntas/:id, preguntas/:id/editar.

Accesibles para ADMIN y USER: test, test/:id, examen/:testId, realizaciones y la nueva ruta perfil.

Redirección por defecto: '' y '**' apuntan a 'test'.

TypeScript
import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';
import { LoginPage } from './components/auth/login-page/login-page';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { UsuarioPerfilPage } from './components/usuario/usuario-perfil-page/usuario-perfil-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';

export const routes: Routes = [
  // Públicas
  { path: 'login', component: LoginPage },
  {
    path: 'register',
    loadComponent: () =>
      import('./components/auth/register-page/register-page').then((m) => m.RegisterPage),
  },

  { path: '', redirectTo: 'test', pathMatch: 'full' },

  // Solo ADMIN
  {
    path: 'usuarios',
    component: UsuarioPage,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas',
    component: EtiquetaPage,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
  },
  {
    path: 'etiquetas/nueva',
    component: NuevaEtiquetaComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
  },
  {
    path: 'test/nuevo',
    component: TestForm,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
  },
  {
    path: 'test/:id/preguntas/anadir',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/test/test-preguntas-add-page/test-preguntas-add-page').then(
        (m) => m.TestPreguntasAddPage,
      ),
  },
  {
    path: 'test/:id/preguntas',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/test/test-preguntas-page/test-preguntas-page').then(
        (m) => m.TestPreguntasPage,
      ),
  },
  {
    path: 'test/:id/editar',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/test/test-edit-page/test-edit-page').then((m) => m.TestEditPage),
  },
  {
    path: 'preguntas/nueva',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
  },
  {
    path: 'preguntas/:id/editar',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),
  },
  {
    path: 'preguntas/:id',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/pregunta-detalle/pregunta-detalle').then(
        (m) => m.PreguntaDetalle,
      ),
  },
  {
    path: 'preguntas',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    loadComponent: () =>
      import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
  },

  // Accesibles para ADMIN y USER
  {
    path: 'test',
    component: TestsPage,
    canActivate: [authGuard],
  },
  {
    path: 'test/:id',
    component: TestDetailPage,
    canActivate: [authGuard],
  },
  {
    path: 'realizaciones',
    component: PanelEstadisticasPage,
    canActivate: [authGuard],
  },
  {
    path: 'examen/:testId',
    component: ExamenPage,
    canActivate: [authGuard],
  },
  {
    path: 'perfil',
    component: UsuarioPerfilPage,
    canActivate: [authGuard],
  },

  { path: '**', redirectTo: 'test' },
];
Con esto, si un usuario USER intenta entrar manualmente a cualquiera de las rutas de administración (incluida la edición o gestión de preguntas de un test), el roleGuard lo redirigirá automáticamente a /test. Y en app.ts, si también ocultas el navbar en /register además de /login, te quedará redondo.

dame el .html del navbar completo

Aquí tienes el navbar.html completo, manteniendo tu estructura y estilos originales, ya adaptado con la separación de roles (@if (esAdmin()), tuEspacioItems(), gestionItems()), el enlace a /perfil en el bloque inferior y el botón para cerrar sesión:

HTML
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      [routerLink]="esAdmin() ? '/usuarios' : '/test'"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems(); track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN (solo ADMIN) -->
    @if (esAdmin()) {
      <div>
        <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
          Gestión
        </div>
        <nav class="nav flex-column gap-1" aria-label="Gestión">
          @for (item of gestionItems(); track item.route) {
            <a
              [routerLink]="item.route"
              routerLinkActive="active-nav"
              class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
            >
              {{ item.label }}
            </a>
          }
        </nav>
      </div>
    }
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-2 bg-white">
      <a
        routerLink="/perfil"
        class="d-flex align-items-center gap-3 text-decoration-none min-w-0 flex-grow-1"
      >
        <div
          class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
        >
          {{ iniciales() }}
        </div>
        <div class="min-w-0">
          <div class="fw-semibold text-dark small text-truncate">
            {{ usuarioActivo()?.nombre ?? 'Usuario' }}
          </div>
          <div class="text-secondary x-small text-truncate">
            {{ esAdmin() ? 'Administradora' : 'Opositor' }}
          </div>
        </div>
      </a>

      <button
        type="button"
        class="btn btn-sm btn-link text-secondary p-1 logout-btn flex-shrink-0"
        (click)="cerrarSesion()"
        title="Cerrar sesión"
        aria-label="Cerrar sesión"
      >
        <svg
          width="18"
          height="18"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="1.8"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
          <polyline points="16 17 21 12 16 7" />
          <line x1="21" x2="9" y1="12" y2="12" />
        </svg>
      </button>
    </div>
  </div>
</aside>
Property 'esAdmin' does not exist on type 'TestsPage'.

tests-page.ts(12, 16): Error occurs in the template of component TestsPage.

Ese error ocurre porque estás usando esAdmin() en la plantilla tests-page.html, pero todavía no has declarado la señal esAdmin ni cargado el usuario activo en tests-page.ts.

Añade lo siguiente en tu tests-page.ts:

TypeScript
import { Component, OnInit, inject, signal } from '@angular/core'; // Asegúrate de incluir signal, OnInit, inject
import { UsuarioService } from '../../../services/usuario.service'; // Ajusta la ruta si es distinta

// Dentro de la clase TestsPage:
private readonly usuarioService = inject(UsuarioService);
readonly esAdmin = signal(false);

ngOnInit(): void {
  // ...tu código actual de carga de tests...

  this.usuarioService.getMe().subscribe({
    next: (u) => this.esAdmin.set(u.rol === 'ADMIN'),
    error: () => this.esAdmin.set(false),
  });
}
(Si TestsPage ya implementa OnInit y tiene su propio ngOnInit(), solo añade el bloque de this.usuarioService.getMe().subscribe(...) dentro del ngOnInit() existente sin duplicar el método).

Funciona bien, pero necesita cambios.

Ademas de en el boton inferior del navbar, agrega un enlace en el navbar para ir a mi perfil. En la pagina de detalle de un test, un usuario estandar deberia poder realizarlo para ir a la antigua pagina de examen, pero no alterar sus elementos. Dime si necesitas algun archivo o ayuda al tomar una decision

La primera parte (añadir el enlace "Mi perfil" en el navbar) la podemos hacer ya mismo sin necesidad de ver ningún archivo extra. Solo tienes que añadir { label: 'Mi perfil', route: '/perfil' } en tu tuEspacioItems dentro de navbar.ts:

TypeScript
  readonly tuEspacioItems = computed<NavItem[]>(() => {
    const items: NavItem[] = [
      { label: 'Tests', route: '/test' },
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
(Si prefieres que "Mi perfil" solo le salga al usuario estándar y no al admin, lo metemos dentro de un if (!this.esAdmin()).)

Para la segunda parte (TestDetailPage: que el USER vea el botón de realizar el test hacia /examen/:testId, pero no pueda editar ni alterar sus elementos), sí necesito que me pases:

test-detail-page.html (y test-detail-page.ts si tiene métodos de edición, borrado o gestión de preguntas).

Con esos dos archivos te oculto exactamente los botones/acciones de edición y gestión de preguntas con @if (esAdmin()), manteniendo intacto el botón para iniciar el examen (/examen/:testId).

Y si necesitas ayuda para decidir algo más, confírmame solo una cosa: en el navbar, ¿"Mi perfil" lo ven ambos roles o solo el usuario estándar (USER)?

<div class="min-vh-100 bg-page-light">

<!-- Barra superior -->

<header class="bg-white border-bottom py-3 px-4 px-lg-5">

<div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">

<nav aria-label="breadcrumb">

<ol class="breadcrumb mb-0 small">

<li class="breadcrumb-item text-secondary">Mi espacio</li>

<li class="breadcrumb-item">

<a routerLink="/test" class="text-decoration-none text-secondary">Tests</a>

</li>

<li class="breadcrumb-item active text-dark fw-medium" aria-current="page">

{{ test()?.nombre || 'Detalle del test' }}

</li>

</ol>

</nav>

</div>

</header>



<!-- Contenido principal -->

<main class="container-fluid py-4 px-4 px-lg-5">

<div class="mb-4">

<a routerLink="/test" class="btn btn-outline-secondary btn-sm">

← Volver al catálogo

</a>

</div>



@if (cargando()) {

<div class="card border rounded-4 shadow-none">

<div class="card-body text-center py-5">

<div class="spinner-border text-primary mb-2" role="status">

<span class="visually-hidden">Cargando...</span>

</div>

<div class="text-secondary small">Cargando detalle del test...</div>

</div>

</div>

} @else if (error()) {

<div class="card border rounded-4 shadow-none">

<div class="card-body p-4">

<div class="alert alert-danger mb-3" role="alert">

{{ error() }}

</div>

<a routerLink="/test" class="btn btn-primary btn-sm">

Volver al catálogo de tests

</a>

</div>

</div>

} @else if (test(); as detalle) {

<!-- Cabecera del test -->

<div class="card border rounded-4 shadow-none mb-4">

<div class="card-body p-4">

<div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-2">

<h1 class="h3 fw-bold text-dark mb-0">{{ detalle.nombre }}</h1>

<a [routerLink]="['/test', detalle.id, 'editar']" class="btn btn-outline-primary btn-sm">

Editar

</a>

</div>



<p class="text-secondary mb-3">

{{ detalle.descripcion || 'Sin descripción.' }}

</p>



@if (detalle.etiquetas.length > 0) {

<div class="d-flex flex-wrap gap-2">

@for (etiqueta of detalle.etiquetas; track $index) {

<span class="badge rounded-pill fw-normal bg-light text-dark border"

[style.background-color]="etiqueta?.color || null" [class.text-white]="!!etiqueta?.color">

{{ etiqueta?.nombre || etiqueta }}

</span>

}

</div>

}

</div>

</div>



<!-- Lista de preguntas -->

<div class="card border rounded-4 shadow-none">

<div class="card-body p-4">

<div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">

<h2 class="h5 fw-semibold text-dark mb-0">

Preguntas ({{ preguntasOrdenadas().length }})

</h2>

<div class="d-flex flex-wrap gap-2">

<a [routerLink]="['/test', detalle.id, 'preguntas']" class="btn btn-outline-secondary btn-sm">

Ver lista de preguntas

</a>

<a [routerLink]="['/test', detalle.id, 'preguntas', 'anadir']" class="btn btn-primary btn-sm">

+ Añadir pregunta

</a>

</div>

</div>



@if (preguntasOrdenadas().length === 0) {

<div class="text-center py-4 text-secondary small">

<p class="mb-3">Este test todavía no tiene preguntas asignadas.</p>

<a [routerLink]="['/test', detalle.id, 'preguntas', 'anadir']" class="btn btn-outline-primary btn-sm">

+ Añadir la primera pregunta

</a>

</div>

} @else {

<ol class="list-group list-group-flush">

@for (pregunta of preguntasOrdenadas(); track pregunta.preguntaId) {

<li class="list-group-item px-0 py-3 d-flex justify-content-between align-items-start gap-3">

<div class="d-flex gap-2">

<span class="fw-semibold text-primary">{{ pregunta.orden }}.</span>

<span class="text-dark">{{ pregunta.enunciado }}</span>

</div>



<span class="badge bg-light text-dark border text-nowrap">

{{ pregunta.puntuacion }} pts

</span>

</li>

}

</ol>

}

</div>

</div>

}

</main>

</div>



import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { ActivatedRoute, RouterLink } from '@angular/router';

import { TestDetalle } from '../../../interfaces/test';

import { TestService } from '../../../services/tests';



@Component({

selector: 'app-test-detail-page',

imports: [RouterLink],

templateUrl: './test-detail-page.html',

styleUrl: './test-detail-page.css',

})

export class TestDetailPage implements OnInit {

private readonly route = inject(ActivatedRoute);

private readonly testService = inject(TestService);

private readonly destroyRef = inject(DestroyRef);



readonly test = signal<TestDetalle | null>(null);

readonly cargando = signal<boolean>(true);

readonly error = signal<string | null>(null);



// Preguntas ordenadas ascendentemente por el campo 'orden'

readonly preguntasOrdenadas = computed(() => {

const detalle = this.test();

if (!detalle?.preguntas) {

return [];

}

return [...detalle.preguntas].sort((a, b) => a.orden - b.orden);

});



ngOnInit(): void {

this.route.paramMap

.pipe(takeUntilDestroyed(this.destroyRef))

.subscribe((params) => {

const idParam = params.get('id');

const id = Number(idParam);



if (!idParam || Number.isNaN(id) || id <= 0) {

this.test.set(null);

this.cargando.set(false);

this.error.set('El identificador del test no es válido.');

return;

}



this.cargarDetalle(id);

});

}



private cargarDetalle(id: number): void {

this.cargando.set(true);

this.error.set(null);

this.test.set(null);



this.testService.getById(id).subscribe({

next: (detalle) => {

this.test.set(detalle);

this.cargando.set(false);

},

error: (err) => {

this.test.set(null);

this.cargando.set(false);

if (err?.status === 404) {

this.error.set('No se ha encontrado el test solicitado.');

} else {

this.error.set(

err?.error?.message ?? 'No se pudo cargar el detalle del test. Inténtalo de nuevo más tarde.'

);

}

},

});

}

}

Con test-detail-page.html y test-detail-page.ts ya tienes todo listo para proteger los botones de edición/gestión de preguntas y añadir el botón para realizar el examen (/examen/:testId).

Aquí tienes los dos archivos actualizados:

1. test-detail-page.ts
Inyectamos UsuarioService para determinar si el usuario activo es ADMIN mediante la señal esAdmin:

TypeScript
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TestDetalle } from '../../../interfaces/test';
import { TestService } from '../../../services/tests';
import { UsuarioService } from '../../../services/usuario.service';

@Component({
  selector: 'app-test-detail-page',
  imports: [RouterLink],
  templateUrl: './test-detail-page.html',
  styleUrl: './test-detail-page.css',
})
export class TestDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly testService = inject(TestService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly destroyRef = inject(DestroyRef);

  readonly test = signal<TestDetalle | null>(null);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);
  readonly esAdmin = signal<boolean>(false);

  // Preguntas ordenadas ascendentemente por el campo 'orden'
  readonly preguntasOrdenadas = computed(() => {
    const detalle = this.test();
    if (!detalle?.preguntas) {
      return [];
    }
    return [...detalle.preguntas].sort((a, b) => a.orden - b.orden);
  });

  ngOnInit(): void {
    this.usuarioService
      .getMe()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (usuario) => this.esAdmin.set(usuario.rol === 'ADMIN'),
        error: () => this.esAdmin.set(false),
      });

    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const idParam = params.get('id');
        const id = Number(idParam);

        if (!idParam || Number.isNaN(id) || id <= 0) {
          this.test.set(null);
          this.cargando.set(false);
          this.error.set('El identificador del test no es válido.');
          return;
        }

        this.cargarDetalle(id);
      });
  }

  private cargarDetalle(id: number): void {
    this.cargando.set(true);
    this.error.set(null);
    this.test.set(null);

    this.testService.getById(id).subscribe({
      next: (detalle) => {
        this.test.set(detalle);
        this.cargando.set(false);
      },
      error: (err) => {
        this.test.set(null);
        this.cargando.set(false);
        if (err?.status === 404) {
          this.error.set('No se ha encontrado el test solicitado.');
        } else {
          this.error.set(
            err?.error?.message ?? 'No se pudo cargar el detalle del test. Inténtalo de nuevo más tarde.'
          );
        }
      },
    });
  }
}
2. test-detail-page.html
El botón Realizar test (/examen/:testId) aparece en la cabecera cuando el test tiene al menos una pregunta.

Los botones Editar, Ver lista de preguntas, + Añadir pregunta y + Añadir la primera pregunta quedan envueltos en @if (esAdmin()).

HTML
<div class="min-vh-100 bg-page-light">
    <!-- Barra superior -->
    <header class="bg-white border-bottom py-3 px-4 px-lg-5">
        <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0 small">
                    <li class="breadcrumb-item text-secondary">Mi espacio</li>
                    <li class="breadcrumb-item">
                        <a routerLink="/test" class="text-decoration-none text-secondary">Tests</a>
                    </li>
                    <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
                        {{ test()?.nombre || 'Detalle del test' }}
                    </li>
                </ol>
            </nav>
        </div>
    </header>

    <!-- Contenido principal -->
    <main class="container-fluid py-4 px-4 px-lg-5">
        <div class="mb-4">
            <a routerLink="/test" class="btn btn-outline-secondary btn-sm">
                ← Volver al catálogo
            </a>
        </div>

        @if (cargando()) {
        <div class="card border rounded-4 shadow-none">
            <div class="card-body text-center py-5">
                <div class="spinner-border text-primary mb-2" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
                <div class="text-secondary small">Cargando detalle del test...</div>
            </div>
        </div>
        } @else if (error()) {
        <div class="card border rounded-4 shadow-none">
            <div class="card-body p-4">
                <div class="alert alert-danger mb-3" role="alert">
                    {{ error() }}
                </div>
                <a routerLink="/test" class="btn btn-primary btn-sm">
                    Volver al catálogo de tests
                </a>
            </div>
        </div>
        } @else if (test(); as detalle) {
        <!-- Cabecera del test -->
        <div class="card border rounded-4 shadow-none mb-4">
            <div class="card-body p-4">
                <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-2">
                    <h1 class="h3 fw-bold text-dark mb-0">{{ detalle.nombre }}</h1>
                    <div class="d-flex flex-wrap gap-2">
                        @if (preguntasOrdenadas().length > 0) {
                        <a [routerLink]="['/examen', detalle.id]" class="btn btn-primary btn-sm">
                            Realizar test
                        </a>
                        }
                        @if (esAdmin()) {
                        <a [routerLink]="['/test', detalle.id, 'editar']" class="btn btn-outline-primary btn-sm">
                            Editar
                        </a>
                        }
                    </div>
                </div>

                <p class="text-secondary mb-3">
                    {{ detalle.descripcion || 'Sin descripción.' }}
                </p>

                @if (detalle.etiquetas.length > 0) {
                <div class="d-flex flex-wrap gap-2">
                    @for (etiqueta of detalle.etiquetas; track $index) {
                    <span class="badge rounded-pill fw-normal bg-light text-dark border"
                        [style.background-color]="etiqueta?.color || null" [class.text-white]="!!etiqueta?.color">
                        {{ etiqueta?.nombre || etiqueta }}
                    </span>
                    }
                </div>
                }
            </div>
        </div>

        <!-- Lista de preguntas -->
        <div class="card border rounded-4 shadow-none">
            <div class="card-body p-4">
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
                    <h2 class="h5 fw-semibold text-dark mb-0">
                        Preguntas ({{ preguntasOrdenadas().length }})
                    </h2>
                    @if (esAdmin()) {
                    <div class="d-flex flex-wrap gap-2">
                        <a [routerLink]="['/test', detalle.id, 'preguntas']" class="btn btn-outline-secondary btn-sm">
                            Ver lista de preguntas
                        </a>
                        <a [routerLink]="['/test', detalle.id, 'preguntas', 'anadir']" class="btn btn-primary btn-sm">
                            + Añadir pregunta
                        </a>
                    </div>
                    }
                </div>

                @if (preguntasOrdenadas().length === 0) {
                <div class="text-center py-4 text-secondary small">
                    <p class="mb-3">Este test todavía no tiene preguntas asignadas.</p>
                    @if (esAdmin()) {
                    <a [routerLink]="['/test', detalle.id, 'preguntas', 'anadir']" class="btn btn-outline-primary btn-sm">
                        + Añadir la primera pregunta
                    </a>
                    }
                </div>
                } @else {
                <ol class="list-group list-group-flush">
                    @for (pregunta of preguntasOrdenadas(); track pregunta.preguntaId) {
                    <li class="list-group-item px-0 py-3 d-flex justify-content-between align-items-start gap-3">
                        <div class="d-flex gap-2">
                            <span class="fw-semibold text-primary">{{ pregunta.orden }}.</span>
                            <span class="text-dark">{{ pregunta.enunciado }}</span>
                        </div>

                        <span class="badge bg-light text-dark border text-nowrap">
                            {{ pregunta.puntuacion }} pts
                        </span>
                    </li>
                    }
                </ol>
                }
            </div>
        </div>
        }
    </main>
</div>
Con esto, el usuario estándar (USER) entra al detalle del test, ve la descripción, etiquetas, preguntas y el botón Realizar test que lo lleva a /examen/:testId, pero no puede ver ni acceder a ninguna opción de edición o gestión de preguntas.