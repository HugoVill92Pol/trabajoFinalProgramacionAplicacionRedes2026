import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth.interceptor';

/**
 * Configuración global de la aplicación Angular (se pasa a bootstrapApplication en main.ts).
 * "providers" registra los servicios que estarán disponibles en toda la app.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    // Reporta en consola los errores no capturados del navegador.
    provideBrowserGlobalErrorListeners(),
    // Router con las rutas de app.routes.ts. withComponentInputBinding() permite que los
    // parámetros de la URL (ej :id) lleguen directo como input() del componente.
    provideRouter(routes, withComponentInputBinding()),
    // HttpClient con el interceptor que agrega el token JWT a cada petición
    provideHttpClient(withInterceptors([authInterceptor])),
  ],
};
