import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EjemplarService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Ejemplar } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/** Ejemplares que no cupieron en su bloque, con el motivo, y la acción "Ubicar pendientes". */
@Component({
  selector: 'app-ejemplares-pendientes',
  imports: [RouterLink, EstadoCarga, EtiquetaPipe],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Ejemplares pendientes de ubicación</h1>
      <button class="btn btn-primary" type="button" (click)="ubicar()" [disabled]="procesando() || pendientes().length === 0">
        {{ procesando() ? 'Ubicando...' : 'Ubicar pendientes' }}
      </button>
    </div>
    <p class="text-secondary">
      Use "Ubicar pendientes" después de crear un bloque o de retirar ejemplares para volver a intentar ubicarlos.
    </p>

    @if (mensaje()) {
      <div class="alert alert-info">{{ mensaje() }}</div>
    }
    @if (errorAccion()) {
      <div class="alert alert-danger">{{ errorAccion() }}</div>
    }
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table align-middle">
        <thead><tr><th>Código</th><th>Libro</th><th>Motivo</th><th>Ingreso</th></tr></thead>
        <tbody>
          @for (e of pendientes(); track e.id) {
            <tr>
              <td>{{ e.codigo }}</td>
              <td><a [routerLink]="['/libros', e.libroId]">{{ e.libroTitulo }}</a></td>
              <td>{{ e.motivoSinUbicar | etiqueta }}</td>
              <td>{{ e.fechaIngreso }}</td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="text-secondary">No hay ejemplares pendientes. 🎉</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class EjemplaresPendientes implements OnInit {
  private readonly ejemplarService = inject(EjemplarService);

  protected readonly pendientes = signal<Ejemplar[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly procesando = signal(false);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.ejemplarService.listar('PENDIENTE_UBICACION').subscribe({
      next: (e) => {
        this.pendientes.set(e);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected ubicar(): void {
    this.procesando.set(true);
    this.mensaje.set(null);
    this.errorAccion.set(null);
    this.ejemplarService.ubicarPendientes().subscribe({
      next: (r) => {
        this.mensaje.set(`Se ubicaron ${r.ubicados} ejemplar(es). Siguen pendientes: ${r.siguenPendientes.length}.`);
        this.pendientes.set(r.siguenPendientes);
        this.procesando.set(false);
      },
      error: (err) => {
        this.errorAccion.set(mensajeError(err));
        this.procesando.set(false);
      },
    });
  }
}
