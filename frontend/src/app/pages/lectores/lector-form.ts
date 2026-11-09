import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LectorService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { EstadoCarga } from '../../shared/estado-carga';

@Component({
  selector: 'app-lector-form',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-3">{{ id() ? 'Editar lector' : 'Nuevo lector' }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate [hidden]="cargando()" style="max-width: 720px">
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label">Nombre *</label>
          <input class="form-control" formControlName="nombre" [class.is-invalid]="msg('nombre')" />
          <div class="invalid-feedback">{{ msg('nombre') }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label">Apellido *</label>
          <input class="form-control" formControlName="apellido" [class.is-invalid]="msg('apellido')" />
          <div class="invalid-feedback">{{ msg('apellido') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Documento *</label>
          <input class="form-control" formControlName="documento" [class.is-invalid]="msg('documento')" />
          <div class="invalid-feedback">{{ msg('documento') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Email</label>
          <input type="email" class="form-control" formControlName="email" [class.is-invalid]="msg('email')" />
          <div class="invalid-feedback">{{ msg('email') }}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Teléfono</label>
          <input class="form-control" formControlName="telefono" [class.is-invalid]="msg('telefono')" />
          <div class="invalid-feedback">{{ msg('telefono') }}</div>
        </div>
        @if (id()) {
          <div class="col-12">
            <div class="form-check">
              <input class="form-check-input" type="checkbox" id="activo" formControlName="activo" />
              <label class="form-check-label" for="activo">Activo (un lector inactivo no puede suscribirse ni tomar préstamos)</label>
            </div>
          </div>
        }
      </div>

      @if (errorGuardar()) {
        <div class="alert alert-danger mt-3">{{ errorGuardar() }}</div>
      }
      <div class="mt-4 d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">{{ guardando() ? 'Guardando...' : 'Guardar' }}</button>
        <a class="btn btn-outline-secondary" [routerLink]="id() ? ['/lectores', id()] : ['/lectores']">Cancelar</a>
      </div>
    </form>
  `,
})
export class LectorForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly lectorService = inject(LectorService);
  private readonly router = inject(Router);

  readonly id = input<string>();

  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardar = signal<string | null>(null);

  protected readonly form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    apellido: ['', [Validators.required, Validators.maxLength(80)]],
    documento: ['', [Validators.required, Validators.maxLength(20), Validators.pattern(/^[0-9A-Za-z.-]+$/)]],
    email: ['', [Validators.email, Validators.maxLength(120)]],
    telefono: ['', [Validators.maxLength(30)]],
    activo: [true],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.cargando.set(true);
      this.lectorService.obtener(+id).subscribe({
        next: (l) => {
          this.form.patchValue({ ...l, email: l.email ?? '', telefono: l.telefono ?? '' });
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
    const v = this.form.getRawValue();
    // Los campos opcionales vacíos se envían como null
    const datos = { ...v, email: v.email || null, telefono: v.telefono || null } as never;
    const id = this.id();
    const peticion = id ? this.lectorService.actualizar(+id, datos) : this.lectorService.crear(datos);
    peticion.subscribe({
      next: (l) => this.router.navigate(['/lectores', l.id]),
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
