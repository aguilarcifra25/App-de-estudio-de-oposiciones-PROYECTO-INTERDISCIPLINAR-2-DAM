import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { TestsPage } from './components/test/tests-page/tests-page';

export const routes: Routes = [
    { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
    { path: 'usuarios', component: UsuarioPage },
    { path: 'etiquetas', component: EtiquetaPage },
    {
        path: 'preguntas',
        loadComponent: () =>
            import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
    },
    { path: '**', redirectTo: 'usuarios' },
];
