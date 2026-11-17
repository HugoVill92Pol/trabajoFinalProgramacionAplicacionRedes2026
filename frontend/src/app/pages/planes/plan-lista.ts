import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PlanService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Plan } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

/** Lista de planes de membresía (ruta /planes), con acciones de editar y eliminar. */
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
  /** Servicio que llama a la API de planes. */
  private readonly planService = inject(PlanService);

  /** Planes (activos e inactivos) que se muestran en la tabla. */
  protected readonly planes = signal<Plan[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** Mensaje de error de una acción (eliminar, devolver, etc.), o null. */
  protected readonly errorAccion = signal<string | null>(null);

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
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

  /** Elimina el plan (previa confirmación) y recarga la lista. El backend lo rechaza si ya tiene suscripciones. */
  protected eliminar(p: Plan): void {
    if (!confirm(`¿Eliminar el plan ${p.nombre}?`)) return;
    this.errorAccion.set(null);
    this.planService.eliminar(p.id).subscribe({
      next: () => this.cargar(),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }
}
