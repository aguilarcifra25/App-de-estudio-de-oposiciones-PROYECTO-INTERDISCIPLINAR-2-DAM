import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { UsuarioService } from '../services/usuario';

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