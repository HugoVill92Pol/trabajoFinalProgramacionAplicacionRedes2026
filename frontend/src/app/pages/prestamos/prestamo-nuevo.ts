import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { LectorService, LibroService, PrestamoService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { Ejemplar, Lector, Libro } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

/**
 * Registro de préstamo: se elige el lector y el ejemplar (se puede escribir el código leído
 * del código de barras o elegir un libro y uno de sus ejemplares disponibles).
 * Las reglas (suscripción vigente, máximo de libros, etc.) las valida la API.
 */
@Component({
  selector: 'app-prestamo-nuevo',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-3">Nuevo préstamo</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="registrar()" novalidate [hidden]="cargando()" style="max-width: 720px">
      <div class="mb-3">
        <label class="form-label">Lector *</label>
        <select class="form-select" formControlName="lectorId" [class.is-invalid]="msg('lectorId')">
          <option [ngValue]="null">Seleccione...</option>
          @for (l of lectores(); track l.id) {
            <option [ngValue]="l.id">{{ l.apellido }}, {{ l.nombre }} ({{ l.numeroSocio }}) — {{ l.prestamosActivos }} préstamo(s) activo(s)</option>
          }
        </select>
        <div class="invalid-feedback">{{ msg('lectorId') }}</div>
        <div class="form-text">Solo se listan lectores activos con suscripción vigente.</div>
      </div>

      <div class="row g-3 mb-3">
        <div class="col-md-6">
          <label class="form-label">Buscar ejemplar por libro</label>
          <select class="form-select" (change)="elegirLibro($any($event.target).value)">
            <option value="">Seleccione un libro...</option>
            @for (l of librosConStock(); track l.id) {
              <option [value]="l.id">{{ l.titulo }} ({{ l.stockDisponible }} disp.)</option>
            }
          </select>
        </div>
        <div class="col-md-6">
          <label class="form-label">Ejemplares disponibles</label>
          <select class="form-select" (change)="form.controls.ejemplarCodigo.setValue($any($event.target).value)"
                  [disabled]="disponibles().length === 0">
            <option value="">{{ disponibles().length ? 'Seleccione...' : '—' }}</option>
            @for (e of disponibles(); track e.id) {
              <option [value]="e.codigo">{{ e.codigo }} (bloque {{ e.bloqueCodigo }}, fila {{ e.fila }})</option>
            }
          </select>
        </div>
      </div>

      <div class="mb-3">
        <label class="form-label">Código del ejemplar *</label>
        <input class="form-control" formControlName="ejemplarCodigo" placeholder="ej.: EJ-000001"
               [class.is-invalid]="msg('ejemplarCodigo')" />
        <div class="invalid-feedback">{{ msg('ejemplarCodigo') }}</div>
      </div>

      @if (errorGuardar()) {
        <div class="alert alert-danger">{{ errorGuardar() }}</div>
      }
      <div class="d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">{{ guardando() ? 'Registrando...' : 'Registrar préstamo' }}</button>
        <a class="btn btn-outline-secondary" routerLink="/prestamos">Cancelar</a>
      </div>
    </form>
  `,
})
export class PrestamoNuevo implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly lectorService = inject(LectorService);
  private readonly libroService = inject(LibroService);
  private readonly prestamoService = inject(PrestamoService);
  private readonly router = inject(Router);

  /** Parámetro ?lector= para venir preseleccionado desde el detalle del lector. */
  readonly lector = input<string>();

  protected readonly lectores = signal<Lector[]>([]);
  private readonly libros = signal<Libro[]>([]);
  protected readonly librosConStock = computed(() => this.libros().filter((l) => l.stockDisponible > 0));
  protected readonly disponibles = signal<Ejemplar[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardar = signal<string | null>(null);

  protected readonly form = this.fb.group({
    lectorId: this.fb.control<number | null>(null, Validators.required),
    ejemplarCodigo: ['', Validators.required],
  });

  ngOnInit(): void {
    forkJoin({ lectores: this.lectorService.listar(), libros: this.libroService.listar() }).subscribe({
      next: ({ lectores, libros }) => {
        this.lectores.set(lectores.filter((l) => l.activo && l.suscripcionVigente));
        this.libros.set(libros);
        const preseleccionado = this.lector();
        if (preseleccionado) {
          this.form.controls.lectorId.setValue(+preseleccionado);
        }
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected elegirLibro(libroId: string): void {
    this.disponibles.set([]);
    if (!libroId) return;
    this.libroService.ejemplares(+libroId).subscribe({
      next: (e) => this.disponibles.set(e.filter((x) => x.estado === 'DISPONIBLE')),
      error: (err) => this.errorGuardar.set(mensajeError(err)),
    });
  }

  protected msg(campo: string): string | null {
    return mensajeValidacion(this.form.get(campo));
  }

  protected registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.errorGuardar.set(null);
    const { lectorId, ejemplarCodigo } = this.form.getRawValue();
    this.prestamoService.registrar(lectorId!, ejemplarCodigo.trim()).subscribe({
      next: (p) => {
        alert(`Préstamo registrado. Devolver hasta el ${p.fechaDevolucionPrevista}.`);
        this.router.navigate(['/prestamos']);
      },
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
