import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';
import { LoginPage } from './components/auth/login-page/login-page';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';
import { UsuarioPerfilPage } from './components/usuario/usuario-perfil-page/usuario-perfil-page';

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
        path: 'test/simulacro',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/test/test-simulacro-page/test-simulacro-page').then(
                (m) => m.TestSimulacroPage,
            ),
    },
    {
        path: 'preguntas/nueva',
        canActivate: [authGuard, roleGuard(['ADMIN'])],
        loadComponent: () =>
            import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
    },
    {
        path: 'preguntas/importar',
        canActivate: [authGuard, roleGuard(['ADMIN'])],
        loadComponent: () =>
            import('./components/pregunta/preguntas-importar/preguntas-importar').then(
                (m) => m.PreguntasImportar,
            ),
    },
    {
        path: 'preguntas/:id/editar',
        canActivate: [authGuard, roleGuard(['ADMIN'])],
        loadComponent: () =>
            import('./components/pregunta/pregunta-editar/pregunta-editar').then(
                (m) => m.PreguntaEditar,
            ),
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
            import('./components/pregunta/preguntas-page/preguntas-page').then(
                (m) => m.PreguntasPage,
            ),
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
        path: 'historial',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/realizaciones/historial-page/historial-page').then(
                (m) => m.HistorialPage,
            ),
    },
    {
        path: 'historial/:id',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/realizaciones/historial-detalle-page/historial-detalle-page').then(
                (m) => m.HistorialDetallePage,
            ),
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
    {
      path: 'repaso/:realizacionId',
      canActivate: [authGuard],
      loadComponent: () =>
        import('./components/realizaciones/repaso-page/repaso-page')
          .then((m) => m.RepasoPage),
    },
    
    { path: '**', redirectTo: 'test' },
];