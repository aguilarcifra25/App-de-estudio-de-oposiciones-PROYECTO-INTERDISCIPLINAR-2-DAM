import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';
import { TestEditPage } from './components/test/test-edit-page/test-edit-page';

export const routes: Routes = [
    { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
    { path: 'usuarios', component: UsuarioPage },
    { path: 'etiquetas', component: EtiquetaPage },
    { path: 'etiquetas/nueva', component: NuevaEtiquetaComponent },
    { path: 'test', component: TestsPage },
    { path: 'test/nuevo', component: TestForm},
    {
        path: 'test/:id',
        loadComponent: () =>
            import('./components/test/test-detail-page/test-detail-page').then(
            (m) => m.TestDetailPage
            ),
    },
    {
        path: 'test/:id/editar',
        loadComponent: () =>
            import('./components/test/test-edit-page/test-edit-page').then((m) => m.TestEditPage),
    },
    { path: 'test/nuevo', component: TestForm },
    {
        path: 'test/:id/preguntas/anadir',
        loadComponent: () =>
            import('./components/test/test-preguntas-add-page/test-preguntas-add-page').then(
            (m) => m.TestPreguntasAddPage,
            ),
    },
    {
        path: 'test/:id/preguntas',
        loadComponent: () =>
        import('./components/test/test-preguntas-page/test-preguntas-page').then(
            (m) => m.TestPreguntasPage
        ),
    },
    { path: 'realizaciones', component: PanelEstadisticasPage },
    { path: 'examen/:testId', component: ExamenPage },
    {
        path: 'preguntas/nueva',
        loadComponent: () =>
            import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
    },
    {
        path: 'preguntas/:id/editar',
        loadComponent: () =>
            import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),
    },
    {
        path: 'preguntas/:id',
        loadComponent: () =>
            import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),
    },
    {
        path: 'preguntas',
        loadComponent: () =>
            import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
    },
    { path: '**', redirectTo: 'usuarios' },
];