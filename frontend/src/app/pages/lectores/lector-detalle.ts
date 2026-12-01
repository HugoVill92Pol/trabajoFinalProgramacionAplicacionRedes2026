import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, Observable } from 'rxjs';
import { LectorService, PlanService, SuscripcionService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Lector, MedioPago, Plan, Prestamo, Suscripcion } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/** Detalle del lector: datos, suscripción actual (crear, pagar, cancelar), historial de pagos y préstamos. */
/**
 * Detalle de un lector (ruta /lectores/:id): datos personales, suscripción actual con sus pagos,
 * historial de préstamos y acciones de membresía (suscribir, pagar/renovar, cancelar, eliminar).
 */
@Component({
  selector: 'app-lector-detalle',
  imports: [RouterLink, FormsModule, EstadoCarga, EtiquetaPipe, CurrencyPipe],
  template: `
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (lector(); as l) {
      <div class="d-flex justify-content-between align-items-start mb-3">
        <div>
          <h1 class="h3 mb-1">{{ l.nombre }} {{ l.apellido }}
            @if (!l.activo) { <span class="badge text-bg-secondary fs-6">Inactivo</span> }
          </h1>
          <div class="text-secondary">Socio {{ l.numeroSocio }} · Doc. {{ l.documento }} · {{ l.email }} · {{ l.telefono }}</div>
        </div>
        <div class="d-flex gap-2">
          @if (l.suscripcionVigente && l.activo) {
            <a class="btn btn-success" routerLink="/prestamos/nuevo" [queryParams]="{ lector: l.id }">+ Préstamo</a>
          }
          <a class="btn btn-outline-primary" [routerLink]="['/lectores', l.id, 'editar']">Editar</a>
          <button class="btn btn-outline-danger" type="button" (click)="eliminar(l)">Eliminar</button>
        </div>
      </div>

      @if (mensaje()) { <div class="alert alert-info">{{ mensaje() }}</div> }
      @if (errorAccion()) { <div class="alert alert-danger">{{ errorAccion() }}</div> }

      <!-- Suscripción actual -->
      <div class="card mb-4">
        <div class="card-header">Suscripción</div>
        <div class="card-body">
          @if (activa(); as s) {
            <p class="mb-2">
              Plan <strong>{{ s.planNombre }}</strong> · desde {{ s.fechaInicio }} · vence <strong>{{ s.fechaVencimiento }}</strong>
              @if (s.vigente) {
                <span class="badge text-bg-success ms-1">Vigente</span>
              } @else {
                <span class="badge text-bg-danger ms-1">Vencida</span>
              }
            </p>
            <form class="row g-2 align-items-end" (ngSubmit)="pagar(s)">
              <div class="col-auto">
                <label class="form-label small mb-0">Meses</label>
                <input type="number" min="1" max="12" class="form-control form-control-sm" style="width: 80px"
                       name="meses" [(ngModel)]="meses" />
              </div>
              <div class="col-auto">
                <label class="form-label small mb-0">Medio de pago</label>
                <select class="form-select form-select-sm" name="medio" [(ngModel)]="medioPago">
                  @for (m of medios; track m) { <option [value]="m">{{ m | etiqueta }}</option> }
                </select>
              </div>
              <div class="col-auto">
                <button class="btn btn-sm btn-primary" type="submit" [disabled]="procesando()">Registrar pago</button>
              </div>
              <div class="col-auto">
                <button class="btn btn-sm btn-outline-danger" type="button" (click)="cancelar(s)" [disabled]="procesando()">
                  Cancelar suscripción
                </button>
              </div>
            </form>
          } @else {
            <p class="text-secondary">El lector no tiene una suscripción activa.</p>
            @if (l.activo) {
              <form class="row g-2 align-items-end" (ngSubmit)="suscribir(l)">
                <div class="col-auto">
                  <label class="form-label small mb-0">Plan</label>
                  <select class="form-select form-select-sm" name="plan" [(ngModel)]="planId">
                    @for (p of planes(); track p.id) {
                      <option [ngValue]="p.id">{{ p.nombre }} — {{ p.precioMensual | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}/mes</option>
                    }
                  </select>
                </div>
                <div class="col-auto">
                  <label class="form-label small mb-0">Meses</label>
                  <input type="number" min="1" max="12" class="form-control form-control-sm" style="width: 80px"
                         name="meses" [(ngModel)]="meses" />
                </div>
                <div class="col-auto">
                  <label class="form-label small mb-0">Medio de pago</label>
                  <select class="form-select form-select-sm" name="medio" [(ngModel)]="medioPago">
                    @for (m of medios; track m) { <option [value]="m">{{ m | etiqueta }}</option> }
                  </select>
                </div>
                <div class="col-auto">
                  <button class="btn btn-sm btn-primary" type="submit" [disabled]="procesando() || !planId">Suscribir y pagar</button>
                </div>
              </form>
            }
          }
        </div>
      </div>

      <!-- Historial de suscripciones y pagos -->
      <h2 class="h5">Pagos</h2>
      <table class="table table-sm mb-4">
        <thead><tr><th>Fecha</th><th>Plan</th><th>Meses</th><th class="text-end">Monto</th><th>Medio</th></tr></thead>
        <tbody>
          @for (s of suscripciones(); track s.id) {
            @for (p of s.pagos; track p.id) {
              <tr>
                <td>{{ p.fechaPago }}</td>
                <td>{{ s.planNombre }} @if (s.estado === 'CANCELADA') { <small class="text-secondary">(cancelada)</small> }</td>
                <td>{{ p.meses }}</td>
                <td class="text-end">{{ p.monto | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}</td>
                <td>{{ p.medioPago | etiqueta }}</td>
              </tr>
            }
          } @empty {
            <tr><td colspan="5" class="text-secondary">Sin pagos registrados.</td></tr>
          }
        </tbody>
      </table>

      <!-- Préstamos -->
      <h2 class="h5">Préstamos</h2>
      <table class="table table-sm">
        <thead><tr><th>Libro</th><th>Ejemplar</th><th>Prestado</th><th>Devolver hasta</th><th>Devuelto</th><th class="text-end">Multa</th></tr></thead>
        <tbody>
          @for (p of prestamos(); track p.id) {
            <tr [class.table-danger]="p.vencido">
              <td>{{ p.libroTitulo }}</td>
              <td>{{ p.ejemplarCodigo }}</td>
              <td>{{ p.fechaPrestamo }}</td>
              <td>{{ p.fechaDevolucionPrevista }} @if (p.vencido) { <span class="badge text-bg-danger">Vencido</span> }</td>
              <td>{{ p.fechaDevolucionReal ?? '—' }}</td>
              <td class="text-end">{{ p.multa | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="text-secondary">Sin préstamos.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class LectorDetalle implements OnInit {
  /** Servicio que llama a la API de lectores. */
  private readonly lectorService = inject(LectorService);
  /** Servicio que llama a la API de planes. */
  private readonly planService = inject(PlanService);
  /** Servicio que llama a la API de suscripciones. */
  private readonly suscripcionService = inject(SuscripcionService);
  /** Router de Angular, para navegar a otra pantalla por código. */
  private readonly router = inject(Router);

  /** Parámetro :id de la URL (obligatorio en esta ruta). Llega como texto; se convierte a número con +this.id(). */
  readonly id = input.required<string>();

  /** Opciones del select "Medio de pago". */
  protected readonly medios: MedioPago[] = ['EFECTIVO', 'TARJETA', 'TRANSFERENCIA'];
  // Valores del mini-formulario de suscripción/pago (enlazados con [(ngModel)]):
  /** Meses a pagar. */
  protected meses = 1;
  /** Medio de pago elegido. */
  protected medioPago: MedioPago = 'EFECTIVO';
  /** Plan elegido al suscribir (por defecto el primero de la lista). */
  protected planId: number | null = null;

  /** Lector mostrado (null hasta que carga). */
  protected readonly lector = signal<Lector | null>(null);
  /** Historial de suscripciones del lector. */
  protected readonly suscripciones = signal<Suscripcion[]>([]);
  /** Historial de préstamos del lector. */
  protected readonly prestamos = signal<Prestamo[]>([]);
  /** Planes activos, para el select al suscribir. */
  protected readonly planes = signal<Plan[]>([]);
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

  /** La suscripción en estado ACTIVA (vigente o vencida), si existe. */
  protected readonly activa = computed(() => this.suscripciones().find((s) => s.estado === 'ACTIVA') ?? null);

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
  private cargar(): void {
    const id = +this.id();
    // forkJoin: hace las 4 peticiones en paralelo y continúa cuando llegaron todas.
    forkJoin({
      lector: this.lectorService.obtener(id),
      suscripciones: this.lectorService.suscripciones(id),
      prestamos: this.lectorService.prestamos(id),
      planes: this.planService.listar(true),
    }).subscribe({
      next: (r) => {
        this.lector.set(r.lector);
        this.suscripciones.set(r.suscripciones);
        this.prestamos.set(r.prestamos);
        this.planes.set(r.planes);
        // ??= asigna solo si planId todavía es null (así no se pierde la elección al recargar).
        this.planId ??= r.planes[0]?.id ?? null;
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  /** Crea una suscripción al plan elegido pagando {@link meses} meses. */
  protected suscribir(l: Lector): void {
    if (!this.planId) return;
    this.ejecutar(this.suscripcionService.crear(l.id, this.planId, this.meses, this.medioPago),
      (s: Suscripcion) => `Suscripción creada. Vence el ${s.fechaVencimiento}.`);
  }

  /** Registra un pago que extiende el vencimiento de la suscripción. */
  protected pagar(s: Suscripcion): void {
    this.ejecutar(this.suscripcionService.pagar(s.id, this.meses, this.medioPago),
      () => `Pago registrado por ${this.meses} mes(es).`);
  }

  /** Cancela la suscripción (previa confirmación). */
  protected cancelar(s: Suscripcion): void {
    if (!confirm('¿Cancelar la suscripción? Ya no admitirá pagos.')) return;
    this.ejecutar(this.suscripcionService.cancelar(s.id), () => 'Suscripción cancelada.');
  }

  /** Elimina el lector (previa confirmación). El backend lo rechaza si tiene historial; en ese caso hay que desactivarlo. */
  protected eliminar(l: Lector): void {
    if (!confirm(`¿Eliminar al lector ${l.nombre} ${l.apellido}?`)) return;
    this.lectorService.eliminar(l.id).subscribe({
      next: () => this.router.navigate(['/lectores']),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }

  /**
   * Ejecuta una acción, muestra el mensaje de éxito (o el error) y recarga la pantalla.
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
