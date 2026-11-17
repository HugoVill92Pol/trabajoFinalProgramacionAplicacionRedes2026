import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EjemplarService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Ejemplar } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/** Ejemplares que no cupieron en su bloque, con el motivo, y la acción "Ubicar pendientes". */
/**
 * Ejemplares pendientes de ubicación (ruta /ejemplares/pendientes): copias que no encontraron lugar
 * en un bloque, con su motivo. El botón "Ubicar pendientes" reintenta ubicarlas (útil después de crear
 * o ampliar un bloque).
 */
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
  /** Servicio que llama a la API de ejemplares. */
  private readonly ejemplarService = inject(EjemplarService);

  /** Ejemplares en estado PENDIENTE_UBICACION. */
  protected readonly pendientes = signal<Ejemplar[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** true mientras se ejecuta una acción en el servidor (evita doble clic). */
  protected readonly procesando = signal(false);
  /** Mensaje de éxito para mostrar al usuario, o null. */
  protected readonly mensaje = signal<string | null>(null);
  /** Mensaje de error de una acción (eliminar, devolver, etc.), o null. */
  protected readonly errorAccion = signal<string | null>(null);

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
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

  /** Pide al backend reintentar la ubicación de todos los pendientes y actualiza la tabla con los que quedan. */
  protected ubicar(): void {
    this.procesando.set(true);
    this.mensaje.set(null);
    this.errorAccion.set(null);
    this.ejemplarService.ubicarPendientes().subscribe({
      next: (r) => {
        this.mensaje.set(`Se ubicaron ${r.ubicados} ejemplar(es). Siguen pendientes: ${r.siguenPendientes.length}.`);
        this.pendientes.set(r.siguenPendientes); // no hace falta recargar: la respuesta ya trae la lista
        this.procesando.set(false);
      },
      error: (err) => {
        this.errorAccion.set(mensajeError(err));
        this.procesando.set(false);
      },
    });
  }
}
