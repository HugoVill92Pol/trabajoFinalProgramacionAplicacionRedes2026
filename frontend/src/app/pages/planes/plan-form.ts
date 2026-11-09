import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { PlanService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { EstadoCarga } from '../../shared/estado-carga';

@Component({
  selector: 'app-plan-form',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-3">{{ id() ? 'Editar plan' : 'Nuevo plan' }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate [hidden]="cargando()" style="max-width: 720px">
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label">Nombre *</label>
          <input class="form-control" formControlName="nombre" [class.is-invalid]="msg('nombre')" />
          <div class="invalid-feedback">{{ msg('nombre') }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label">Precio mensual (Gs.) *</label>
          <input type="number" class="form-control" formControlName="precioMensual" [class.is-invalid]="msg('precioMensual')" />
          <div class="invalid-feedback">{{ msg('precioMensual') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Máximo de libros *</label>
          <input type="number" class="form-control" formControlName="maxLibros" [class.is-invalid]="msg('maxLibros')" />
          <div class="invalid-feedback">{{ msg('maxLibros') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Días de préstamo *</label>
          <input type="number" class="form-control" formControlName="diasPrestamo" [class.is-invalid]="msg('diasPrestamo')" />
          <div class="invalid-feedback">{{ msg('diasPrestamo') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Multa por día (Gs.) *</label>
          <input type="number" class="form-control" formControlName="multaPorDia" [class.is-invalid]="msg('multaPorDia')" />
          <div class="invalid-feedback">{{ msg('multaPorDia') }}</div>
        </div>
        @if (id()) {
          <div class="col-12">
            <div class="form-check">
              <input class="form-check-input" type="checkbox" id="activo" formControlName="activo" />
              <label class="form-check-label" for="activo">Activo (se puede elegir en nuevas suscripciones)</label>
            </div>
          </div>
        }
      </div>
      <p class="form-text mt-2">Los cambios no afectan a los préstamos ya registrados.</p>

      @if (errorGuardar()) {
        <div class="alert alert-danger mt-3">{{ errorGuardar() }}</div>
      }
      <div class="mt-3 d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">{{ guardando() ? 'Guardando...' : 'Guardar' }}</button>
        <a class="btn btn-outline-secondary" routerLink="/planes">Cancelar</a>
      </div>
    </form>
  `,
})
export class PlanForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly planService = inject(PlanService);
  private readonly router = inject(Router);

  readonly id = input<string>();

  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardar = signal<string | null>(null);

  protected readonly form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(50)]],
    precioMensual: this.fb.control<number | null>(null, [Validators.required, Validators.min(1)]),
    maxLibros: this.fb.control<number | null>(2, [Validators.required, Validators.min(1)]),
    diasPrestamo: this.fb.control<number | null>(7, [Validators.required, Validators.min(1)]),
    multaPorDia: this.fb.control<number | null>(0, [Validators.required, Validators.min(0)]),
    activo: [true],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.cargando.set(true);
      this.planService.obtener(+id).subscribe({
        next: (p) => {
          this.form.patchValue(p);
          this.cargando.set(false);
        },
        error: (err) => {
          this.error.set(mensajeError(err));
          this.cargando.set(false);
        },
      });
    }
  }

  protected msg(campo: string): string | null {
    return mensajeValidacion(this.form.get(campo));
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.errorGuardar.set(null);
    const datos = this.form.getRawValue() as never;
    const id = this.id();
    const peticion = id ? this.planService.actualizar(+id, datos) : this.planService.crear(datos);
    peticion.subscribe({
      next: () => this.router.navigate(['/planes']),
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
