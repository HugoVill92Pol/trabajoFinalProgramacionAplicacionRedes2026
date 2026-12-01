import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { API_URL } from './config';

/**
 * Agrega la cabecera "Authorization: Bearer <token>" a cada petición a la API.
 * Si la API responde 401 (token vencido o inválido), cierra la sesión y vuelve al login.
 *
 * Un interceptor es una función por la que pasan TODAS las peticiones de HttpClient
 * antes de salir al servidor (se registra en app.config.ts).
 *
 * @param req  la petición original (es inmutable, por eso se clona para modificarla).
 * @param next función que envía la petición al siguiente interceptor / al servidor.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  /** Servicio de sesión, para leer el token y poder hacer logout. */
  const auth = inject(AuthService);
  /** Token JWT actual (null si no hay sesión). */
  const token = auth.token();
  /**
   * Petición a enviar: si hay token y la URL es de nuestra API, se clona agregando la cabecera.
   * Se compara con API_URL para no mandar el token a servidores de terceros.
   */
  const peticion =
    token && req.url.startsWith(API_URL) ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(peticion).pipe(
    // catchError: se ejecuta si la respuesta fue un error HTTP.
    catchError((err: unknown) => {
      // 401 = no autenticado. Se excluye el propio login, donde 401 significa "contraseña incorrecta".
      if (err instanceof HttpErrorResponse && err.status === 401 && !req.url.endsWith('/auth/login')) {
        auth.logout(true);
      }
      // Se vuelve a lanzar el error para que el componente que hizo la llamada también lo maneje.
      return throwError(() => err);
    }),
  );
};
