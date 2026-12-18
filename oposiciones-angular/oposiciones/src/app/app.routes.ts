import { Routes } from '@angular/router';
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
        path: 'preguntas/importar',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/pregunta/preguntas-importar/preguntas-importar').then((m) => m.PreguntasImportar),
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
    {
        path: 'historial',
        loadComponent: () =>
          import('./components/realizaciones/historial-page/historial-page')
            .then((m) => m.HistorialPage),
    },  
    {   
        path: 'historial/:id',
        loadComponent: () =>
          import('./components/realizaciones/historial-detalle-page/historial-detalle-page')
            .then((m) => m.HistorialDetallePage),
    },  
    { path: '**', redirectTo: 'usuarios' },
];