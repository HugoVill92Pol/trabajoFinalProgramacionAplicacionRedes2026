import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/**
 * Componente raíz: solo contiene el router. El menú está en Shell.
 * <router-outlet /> es el "hueco" donde Angular dibuja el componente de la ruta actual
 * (Login, o Shell con sus páginas hijas).
 */
@Component({
  selector: 'app-root', // etiqueta <app-root> que está en index.html
  imports: [RouterOutlet],
  template: `<router-outlet />`,
})
export class App {}
