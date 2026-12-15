import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';

export const routes: Routes = [
    { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
    { path: 'usuarios', component: UsuarioPage },
    { path: 'etiquetas', component: EtiquetaPage },
    { path: 'realizaciones', component: PanelEstadisticasPage },
    { path: '**', redirectTo: 'usuarios' },
];