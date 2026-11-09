import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PlanService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Plan } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

@Component({
  selector: 'app-plan-lista',
  imports: [RouterLink, EstadoCarga, CurrencyPipe],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Planes</h1>
      <a class="btn btn-primary" routerLink="/planes/nuevo">+ Nuevo plan</a>
    </div>
    @if (errorAccion()) { <div class="alert alert-danger">{{ errorAccion() }}</div> }
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table align-middle">
        <thead>
          <tr><th>Nombre</th><th class="text-end">Precio mensual</th><th class="text-end">Máx. libros</th>
            <th class="text-end">Días de préstamo</th><th class="text-end">Multa por día</th><th>Estado</th><th></th></tr>
        </thead>
        <tbody>
          @for (p of planes(); track p.id) {
            <tr [class.text-secondary]="!p.activo">
              <td>{{ p.nombre }}</td>
              <td class="text-end">{{ p.precioMensual | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}</td>
              <td class="text-end">{{ p.maxLibros }}</td>
              <td class="text-end">{{ p.diasPrestamo }}</td>
              <td class="text-end">{{ p.multaPorDia | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}</td>
              <td>
                @if (p.activo) { <span class="badge text-bg-success">Activo</span> }
                @else { <span class="badge text-bg-secondary">Inactivo</span> }
              </td>
              <td class="text-end">
                <a class="btn btn-sm btn-outline-primary" [routerLink]="['/planes', p.id, 'editar']">Editar</a>
                <button class="btn btn-sm btn-outline-danger ms-1" type="button" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="text-secondary">No hay planes.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class PlanLista implements OnInit {
  private readonly planService = inject(PlanService);

  protected readonly planes = signal<Plan[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.planService.listar().subscribe({
      next: (p) => {
        this.planes.set(p);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected eliminar(p: Plan): void {
    if (!confirm(`¿Eliminar el plan ${p.nombre}?`)) return;
    this.errorAccion.set(null);
    this.planService.eliminar(p.id).subscribe({
      next: () => this.cargar(),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }
}
