import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PanelService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { ROLES } from '../../core/config';
import { mensajeError } from '../../core/errores';
import { Panel } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

@Component({
  selector: 'app-panel',
  imports: [RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-4">Hola, {{ auth.usuario()?.nombre }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (datos(); as d) {
      <div class="row g-3 mb-4">
        @if (membresias()) {
          <div class="col-md-3">
            <a class="card text-decoration-none h-100" routerLink="/prestamos">
              <div class="card-body">
                <div class="text-secondary small">Préstamos activos</div>
                <div class="display-6">{{ d.prestamosActivos }}</div>
              </div>
            </a>
          </div>
          <div class="col-md-3">
            <a class="card text-decoration-none h-100" [class.border-danger]="d.prestamosVencidos > 0"
               routerLink="/prestamos" [queryParams]="{ filtro: 'VENCIDO' }">
              <div class="card-body">
                <div class="text-secondary small">Préstamos vencidos</div>
                <div class="display-6" [class.text-danger]="d.prestamosVencidos > 0">{{ d.prestamosVencidos }}</div>
              </div>
            </a>
          </div>
          <div class="col-md-3">
            <a class="card text-decoration-none h-100" routerLink="/lectores">
              <div class="card-body">
                <div class="text-secondary small">Suscripciones vigentes</div>
                <div class="display-6">{{ d.suscripcionesVigentes }}</div>
              </div>
            </a>
          </div>
        }
        @if (inventario()) {
          <div class="col-md-3">
            <a class="card text-decoration-none h-100" [class.border-warning]="d.ejemplaresPendientes > 0"
               routerLink="/ejemplares/pendientes">
              <div class="card-body">
                <div class="text-secondary small">Ejemplares pendientes de ubicación</div>
                <div class="display-6">{{ d.ejemplaresPendientes }}</div>
              </div>
            </a>
          </div>
        }
      </div>

      @if (inventario()) {
        <div class="card">
          <div class="card-header">Libros bajo stock mínimo</div>
          @if (d.librosBajoStockMinimo.length === 0) {
            <div class="card-body text-secondary">Todos los libros tienen el stock mínimo.</div>
          } @else {
            <table class="table mb-0">
              <thead><tr><th>Título</th><th>Autor</th><th class="text-end">Stock</th><th class="text-end">Mínimo</th></tr></thead>
              <tbody>
                @for (l of d.librosBajoStockMinimo; track l.id) {
                  <tr>
                    <td><a [routerLink]="['/libros', l.id]">{{ l.titulo }}</a></td>
                    <td>{{ l.autor }}</td>
                    <td class="text-end text-danger">{{ l.stockTotal }}</td>
                    <td class="text-end">{{ l.stockMinimo }}</td>
                  </tr>
                }
              </tbody>
            </table>
          }
        </div>
      }
    }
  `,
})
export class PanelPage implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly panelService = inject(PanelService);

  protected readonly datos = signal<Panel | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly inventario = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));
  protected readonly membresias = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.MEMBRESIAS));

  ngOnInit(): void {
    this.panelService.resumen().subscribe({
      next: (d) => {
        this.datos.set(d);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }
}
