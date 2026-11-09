import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LectorService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Lector } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

@Component({
  selector: 'app-lector-lista',
  imports: [RouterLink, FormsModule, EstadoCarga],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Lectores</h1>
      <a class="btn btn-primary" routerLink="/lectores/nuevo">+ Nuevo lector</a>
    </div>

    <form class="input-group mb-3" (ngSubmit)="cargar()">
      <input class="form-control" placeholder="Buscar por nombre, apellido, documento o n.º de socio" name="q"
             [(ngModel)]="busqueda" />
      <button class="btn btn-outline-secondary" type="submit">Buscar</button>
    </form>

    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table table-hover align-middle">
        <thead>
          <tr><th>N.º socio</th><th>Apellido y nombre</th><th>Documento</th><th>Suscripción</th><th class="text-end">Préstamos activos</th></tr>
        </thead>
        <tbody>
          @for (l of lectores(); track l.id) {
            <tr [class.text-secondary]="!l.activo">
              <td>{{ l.numeroSocio }}</td>
              <td>
                <a [routerLink]="['/lectores', l.id]">{{ l.apellido }}, {{ l.nombre }}</a>
                @if (!l.activo) { <span class="badge text-bg-secondary ms-1">Inactivo</span> }
              </td>
              <td>{{ l.documento }}</td>
              <td>
                @if (l.suscripcionVigente) {
                  <span class="badge text-bg-success">Vigente</span>
                } @else {
                  <span class="badge text-bg-light text-secondary border">Sin suscripción vigente</span>
                }
              </td>
              <td class="text-end">{{ l.prestamosActivos }}</td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="text-secondary">No se encontraron lectores.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class LectorLista implements OnInit {
  private readonly lectorService = inject(LectorService);

  protected busqueda = '';
  protected readonly lectores = signal<Lector[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.lectorService.listar(this.busqueda.trim()).subscribe({
      next: (l) => {
        this.lectores.set(l);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }
}
