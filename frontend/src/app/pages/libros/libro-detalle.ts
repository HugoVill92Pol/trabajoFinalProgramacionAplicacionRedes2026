import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, Observable } from 'rxjs';
import { EjemplarService, LibroService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { ROLES } from '../../core/config';
import { mensajeError } from '../../core/errores';
import { Ejemplar, Libro } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { colorEstadoEjemplar, EtiquetaPipe } from '../../shared/etiquetas';

/** Detalle de un libro: datos, stock calculado y sus ejemplares (alta, marcar dañado, retirar). */
@Component({
  selector: 'app-libro-detalle',
  imports: [RouterLink, FormsModule, EstadoCarga, EtiquetaPipe],
  template: `
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (libro(); as l) {
      <div class="d-flex justify-content-between align-items-start mb-3">
        <div>
          <h1 class="h3 mb-1">{{ l.titulo }}</h1>
          <div class="text-secondary">{{ l.autor }} · {{ l.editorial }} {{ l.anioPublicacion }}</div>
        </div>
        @if (puedeEditar()) {
          <div class="d-flex gap-2">
            <a class="btn btn-outline-primary" [routerLink]="['/libros', l.id, 'editar']">Editar</a>
            <button class="btn btn-outline-danger" type="button" (click)="eliminar(l)">Eliminar</button>
          </div>
        }
      </div>

      @if (mensaje()) {
        <div class="alert alert-info">{{ mensaje() }}</div>
      }
      @if (errorAccion()) {
        <div class="alert alert-danger">{{ errorAccion() }}</div>
      }

      <div class="row g-3 mb-4">
        <div class="col-md-8">
          <div class="card h-100"><div class="card-body">
            <dl class="row mb-0">
              <dt class="col-sm-4">ISBN</dt><dd class="col-sm-8">{{ l.isbn }}</dd>
              <dt class="col-sm-4">Clasificación CDD</dt><dd class="col-sm-8">{{ l.clasificacionCdd }}</dd>
              <dt class="col-sm-4">Género / Idioma</dt><dd class="col-sm-8">{{ l.genero }} / {{ l.idioma }}</dd>
              <dt class="col-sm-4">Dimensiones</dt>
              <dd class="col-sm-8">alto {{ l.altura }} cm · tapa {{ l.profundidad }} cm · lomo {{ l.grosor }} cm</dd>
            </dl>
          </div></div>
        </div>
        <div class="col-md-4">
          <div class="card h-100" [class.border-danger]="l.bajoStockMinimo"><div class="card-body">
            <div>Disponibles: <strong>{{ l.stockDisponible }}</strong></div>
            <div>Stock total: <strong>{{ l.stockTotal }}</strong></div>
            <div>Stock mínimo: {{ l.stockMinimo }}</div>
            @if (l.bajoStockMinimo) {
              <div class="text-danger mt-2">⚠ Bajo stock mínimo: gestionar compra</div>
            }
          </div></div>
        </div>
      </div>

      <div class="d-flex justify-content-between align-items-center mb-2">
        <h2 class="h5 mb-0">Ejemplares</h2>
        @if (puedeEditar()) {
          <form class="d-flex gap-2" (ngSubmit)="registrar(l)">
            <input type="number" min="1" max="50" class="form-control form-control-sm" style="width: 90px"
                   name="cantidad" [(ngModel)]="cantidad" />
            <button class="btn btn-sm btn-success" type="submit" [disabled]="procesando()">+ Registrar ejemplares</button>
          </form>
        }
      </div>
      <table class="table table-sm align-middle">
        <thead><tr><th>Código</th><th>Estado</th><th>Ubicación</th><th>Ingreso</th><th></th></tr></thead>
        <tbody>
          @for (e of ejemplares(); track e.id) {
            <tr>
              <td>{{ e.codigo }}</td>
              <td><span class="badge" [class]="color(e.estado)">{{ e.estado | etiqueta }}</span></td>
              <td>
                @if (e.bloqueCodigo) {
                  Bloque {{ e.bloqueCodigo }}, fila {{ e.fila }}
                } @else if (e.motivoSinUbicar) {
                  <span class="text-secondary">{{ e.motivoSinUbicar | etiqueta }}</span>
                }
              </td>
              <td>{{ e.fechaIngreso }}</td>
              <td class="text-end">
                @if (puedeEditar()) {
                  @if (e.estado === 'DISPONIBLE') {
                    <button class="btn btn-sm btn-outline-warning" (click)="marcarDanado(e)" [disabled]="procesando()">Marcar dañado</button>
                  }
                  @if (e.estado === 'DANADO' || e.estado === 'PENDIENTE_UBICACION') {
                    <button class="btn btn-sm btn-outline-secondary" (click)="retirar(e)" [disabled]="procesando()">Retirar</button>
                  }
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="text-secondary">Sin ejemplares registrados.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class LibroDetalle implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly ejemplarService = inject(EjemplarService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected cantidad = 1;
  protected readonly libro = signal<Libro | null>(null);
  protected readonly ejemplares = signal<Ejemplar[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly procesando = signal(false);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);
  protected readonly puedeEditar = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));
  protected readonly color = colorEstadoEjemplar;

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    const id = +this.id();
    forkJoin({ libro: this.libroService.obtener(id), ejemplares: this.libroService.ejemplares(id) }).subscribe({
      next: ({ libro, ejemplares }) => {
        this.libro.set(libro);
        this.ejemplares.set(ejemplares);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected registrar(l: Libro): void {
    this.ejecutar(this.libroService.registrarEjemplares(l.id, this.cantidad), (nuevos: Ejemplar[]) => {
      const pendientes = nuevos.filter((e) => e.estado === 'PENDIENTE_UBICACION').length;
      return `Se registraron ${nuevos.length} ejemplar(es): ${nuevos.length - pendientes} ubicado(s), ${pendientes} pendiente(s) de ubicación.`;
    });
  }

  protected marcarDanado(e: Ejemplar): void {
    this.ejecutar(this.ejemplarService.marcarDanado(e.id), () => `El ejemplar ${e.codigo} quedó marcado como dañado.`);
  }

  protected retirar(e: Ejemplar): void {
    if (!confirm(`¿Retirar el ejemplar ${e.codigo}? Es una baja definitiva.`)) return;
    this.ejecutar(this.ejemplarService.retirar(e.id), () => `El ejemplar ${e.codigo} fue retirado.`);
  }

  protected eliminar(l: Libro): void {
    if (!confirm(`¿Eliminar el libro "${l.titulo}"?`)) return;
    this.libroService.eliminar(l.id).subscribe({
      next: () => this.router.navigate(['/libros']),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }

  /** Ejecuta una acción, muestra el resultado y recarga los datos. */
  private ejecutar<T>(accion: Observable<T>, texto: (r: T) => string): void {
    this.procesando.set(true);
    this.mensaje.set(null);
    this.errorAccion.set(null);
    accion.subscribe({
      next: (r) => {
        this.mensaje.set(texto(r));
        this.procesando.set(false);
        this.cargar();
      },
      error: (err) => {
        this.errorAccion.set(mensajeError(err));
        this.procesando.set(false);
      },
    });
  }
}
