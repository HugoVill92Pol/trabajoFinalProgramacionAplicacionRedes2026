import { Component, inject, input, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { BloqueService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Bloque } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

/** Detalle de un bloque con la ocupación de cada fila (calculada por la API). */
@Component({
  selector: 'app-bloque-detalle',
  imports: [RouterLink, EstadoCarga],
  template: `
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (bloque(); as b) {
      <div class="d-flex justify-content-between align-items-start mb-3">
        <div>
          <h1 class="h3 mb-1">Bloque {{ b.codigo }}
            @if (!b.activo) { <span class="badge text-bg-secondary fs-6">Inactivo</span> }
            @if (b.lleno) { <span class="badge text-bg-danger fs-6">Lleno</span> }
          </h1>
          <div class="text-secondary">{{ b.ubicacion }}</div>
        </div>
        <div class="d-flex gap-2">
          <a class="btn btn-outline-primary" [routerLink]="['/bloques', b.id, 'editar']">Editar</a>
          <button class="btn btn-outline-danger" type="button" (click)="eliminar(b)">Eliminar</button>
        </div>
      </div>
      @if (errorAccion()) {
        <div class="alert alert-danger">{{ errorAccion() }}</div>
      }

      <div class="card mb-4"><div class="card-body">
        <dl class="row mb-0">
          <dt class="col-sm-3">Rango CDD</dt><dd class="col-sm-9">{{ b.cddInicio }} – {{ b.cddFin }}</dd>
          <dt class="col-sm-3">Filas</dt>
          <dd class="col-sm-9">{{ b.cantidadFilas }} filas de {{ b.anchuraFila }} cm de largo,
            {{ b.alturaFila }} cm de alto y {{ b.profundidadFila }} cm de profundidad</dd>
          <dt class="col-sm-3">Ejemplares</dt><dd class="col-sm-9">{{ b.cantidadEjemplares }}</dd>
        </dl>
      </div></div>

      <h2 class="h5">Ocupación por fila</h2>
      <table class="table align-middle">
        <thead><tr><th>Fila</th><th>Ejemplares</th><th>Ocupado</th><th>Libre</th><th style="width: 40%"></th></tr></thead>
        <tbody>
          @for (f of b.filas; track f.numero) {
            <tr>
              <td>{{ f.numero }}</td>
              <td>{{ f.cantidadEjemplares }}</td>
              <td>{{ f.espacioOcupado }} cm</td>
              <td>{{ f.espacioLibre }} cm</td>
              <td>
                <div class="progress" role="progressbar">
                  <div class="progress-bar" [class.bg-danger]="porcentaje(f.espacioOcupado, b.anchuraFila) >= 90"
                       [style.width.%]="porcentaje(f.espacioOcupado, b.anchuraFila)"></div>
                </div>
              </td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class BloqueDetalle implements OnInit {
  private readonly bloqueService = inject(BloqueService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly bloque = signal<Bloque | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.bloqueService.obtener(+this.id()).subscribe({
      next: (b) => {
        this.bloque.set(b);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected porcentaje(ocupado: number, total: number): number {
    return Math.min(100, Math.round((ocupado / total) * 100));
  }

  protected eliminar(b: Bloque): void {
    if (!confirm(`¿Eliminar el bloque ${b.codigo}?`)) return;
    this.bloqueService.eliminar(b.id).subscribe({
      next: () => this.router.navigate(['/bloques']),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }
}
