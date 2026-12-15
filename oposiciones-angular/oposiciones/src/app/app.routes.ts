import { Routes } from '@angular/router';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';

export const routes: Routes = [
    { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
    { path: 'usuarios', component: UsuarioPage },
    { path: 'etiquetas', component: EtiquetaPage },
    { path: '**', redirectTo: 'usuarios' },
];
