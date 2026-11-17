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
/**
 * Detalle de un libro (ruta /libros/:id): datos, stock y tabla de sus ejemplares.
 * Inventario puede además registrar copias nuevas, marcar dañado, retirar ejemplares, editar o eliminar el libro.
 */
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
  /** Servicio que llama a la API de libros. */
  private readonly libroService = inject(LibroService);
  /** Servicio que llama a la API de ejemplares. */
  private readonly ejemplarService = inject(EjemplarService);
  /** Servicio de sesión: usuario logueado y sus roles. */
  private readonly auth = inject(AuthService);
  /** Router de Angular, para navegar a otra pantalla por código. */
  private readonly router = inject(Router);

  /** Parámetro :id de la URL (obligatorio en esta ruta). Llega como texto; se convierte a número con +this.id(). */
  readonly id = input.required<string>();

  /** Cantidad de copias a registrar (enlazada al input numérico con ngModel). */
  protected cantidad = 1;
  /** Libro mostrado (null hasta que carga). */
  protected readonly libro = signal<Libro | null>(null);
  /** Ejemplares (copias) del libro. */
  protected readonly ejemplares = signal<Ejemplar[]>([]);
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
  /** true si el usuario puede modificar (admin o gestor de inventario); oculta los botones si no. */
  protected readonly puedeEditar = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));
  /** Referencia a la función de colores, para poder usarla en la plantilla. */
  protected readonly color = colorEstadoEjemplar;

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
  private cargar(): void {
    const id = +this.id();
    // forkJoin: lanza las dos peticiones en paralelo y espera a que terminen ambas.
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

  /** Registra {@link cantidad} copias nuevas y muestra cuántas se ubicaron y cuántas quedaron pendientes. */
  protected registrar(l: Libro): void {
    this.ejecutar(this.libroService.registrarEjemplares(l.id, this.cantidad), (nuevos: Ejemplar[]) => {
      // pendientes: cuántas de las copias nuevas no encontraron lugar en un bloque.
      const pendientes = nuevos.filter((e) => e.estado === 'PENDIENTE_UBICACION').length;
      return `Se registraron ${nuevos.length} ejemplar(es): ${nuevos.length - pendientes} ubicado(s), ${pendientes} pendiente(s) de ubicación.`;
    });
  }

  /** Marca un ejemplar disponible como dañado. */
  protected marcarDanado(e: Ejemplar): void {
    this.ejecutar(this.ejemplarService.marcarDanado(e.id), () => `El ejemplar ${e.codigo} quedó marcado como dañado.`);
  }

  /** Retira (baja definitiva) un ejemplar, previa confirmación con confirm(). */
  protected retirar(e: Ejemplar): void {
    if (!confirm(`¿Retirar el ejemplar ${e.codigo}? Es una baja definitiva.`)) return;
    this.ejecutar(this.ejemplarService.retirar(e.id), () => `El ejemplar ${e.codigo} fue retirado.`);
  }

  /** Elimina el libro (previa confirmación) y vuelve a la lista. El backend lo rechaza si tiene ejemplares. */
  protected eliminar(l: Libro): void {
    if (!confirm(`¿Eliminar el libro "${l.titulo}"?`)) return;
    this.libroService.eliminar(l.id).subscribe({
      next: () => this.router.navigate(['/libros']),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }

  /**
   * Ejecuta una acción, muestra el resultado y recarga los datos.
   * Es genérica (<T>) para servir con cualquier tipo de respuesta.
   *
   * @param accion Observable de la petición a ejecutar.
   * @param texto  función que arma el mensaje de éxito a partir de la respuesta.
   */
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
