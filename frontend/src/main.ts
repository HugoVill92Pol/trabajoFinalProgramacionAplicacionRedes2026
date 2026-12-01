import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

// Punto de entrada del frontend: arranca Angular con el componente raíz (App)
// y la configuración global (router, HttpClient + interceptor) definida en app.config.ts.
bootstrapApplication(App, appConfig)
  .catch((err) => console.error(err));
