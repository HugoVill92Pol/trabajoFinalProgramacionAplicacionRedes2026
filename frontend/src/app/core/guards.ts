import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

// Los "guards" son funciones que el router ejecuta antes de entrar a una ruta (ver app.routes.ts).
// Devuelven true para dejar pasar, o un UrlTree (createUrlTree) para redirigir a otra ruta.

/** Solo deja pasar si hay sesión iniciada; si no, redirige al login. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.autenticado() ? true : inject(Router).createUrlTree(['/login']);
};

/**
 * Solo deja pasar si el usuario tiene alguno de los roles de la ruta (data: { roles: [...] }).
 * Si no los tiene, lo manda al panel. La API igual vuelve a verificar el rol (403).
 *
 * @param route ruta a la que se quiere entrar; de ella se lee route.data['roles'].
 */
export const rolGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  /** Roles permitidos en esta ruta. Si la ruta no define ninguno, queda [] y se permite a todos. */
  const roles = (route.data['roles'] as string[] | undefined) ?? [];
  return roles.length === 0 || auth.tieneRol(...roles) ? true : inject(Router).createUrlTree(['/panel']);
};

/** Evita entrar al login si ya hay sesión. */
export const invitadoGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.autenticado() ? inject(Router).createUrlTree(['/panel']) : true;
};
