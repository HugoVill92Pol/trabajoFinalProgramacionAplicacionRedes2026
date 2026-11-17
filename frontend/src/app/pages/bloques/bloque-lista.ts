import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BloqueService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Bloque } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

/** Lista de bloques con su rango CDD y ocupación (ruta /bloques). Solo inventario. */
@Component({
  selector: 'app-bloque-lista',
  imports: [RouterLink, EstadoCarga],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Bloques</h1>
      <a class="btn btn-primary" routerLink="/bloques/nuevo">+ Nuevo bloque</a>
    </div>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table table-hover align-middle">
        <thead>
          <tr><th>Código</th><th>Ubicación</th><th>Rango CDD</th><th>Filas</th><th class="text-end">Ejemplares</th><th>Estado</th></tr>
        </thead>
        <tbody>
          @for (b of bloques(); track b.id) {
            <tr [class.text-secondary]="!b.activo">
              <td><a [routerLink]="['/bloques', b.id]">{{ b.codigo }}</a></td>
              <td>{{ b.ubicacion }}</td>
              <td>{{ b.cddInicio }} – {{ b.cddFin }}</td>
              <td>{{ b.cantidadFilas }} × {{ b.anchuraFila }} cm</td>
              <td class="text-end">{{ b.cantidadEjemplares }}</td>
              <td>
                @if (!b.activo) {
                  <span class="badge text-bg-secondary">Inactivo</span>
                } @else if (b.lleno) {
                  <span class="badge text-bg-danger">Lleno</span>
                } @else {
                  <span class="badge text-bg-success">Activo</span>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="text-secondary">No hay bloques registrados.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class BloqueLista implements OnInit {
  /** Servicio que llama a la API de bloques. */
  private readonly bloqueService = inject(BloqueService);

  /** Bloques que se muestran en la tabla. */
  protected readonly bloques = signal<Bloque[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.bloqueService.listar().subscribe({
      next: (b) => {
        this.bloques.set(b);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }
}
