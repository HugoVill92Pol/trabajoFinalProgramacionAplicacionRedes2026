import { Component, input } from '@angular/core';

/**
 * Muestra el estado de una carga: un spinner mientras carga o un mensaje de error.
 * Uso: <app-estado-carga [cargando]="cargando()" [error]="error()" />
 */
@Component({
  selector: 'app-estado-carga',
  template: `
    @if (cargando()) {
      <div class="d-flex align-items-center gap-2 text-secondary my-3">
        <div class="spinner-border spinner-border-sm" role="status"></div>
        <span>Cargando...</span>
      </div>
    }
    @if (error()) {
      <div class="alert alert-danger my-3" role="alert">{{ error() }}</div>
    }
  `,
})
export class EstadoCarga {
  readonly cargando = input(false);
  readonly error = input<string | null>(null);
}
