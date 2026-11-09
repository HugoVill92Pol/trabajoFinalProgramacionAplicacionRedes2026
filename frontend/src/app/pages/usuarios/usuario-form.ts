import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UsuarioService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { Rol } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/** Validador: al menos un rol marcado. */
function alMenosUnRol(control: AbstractControl): ValidationErrors | null {
  const valor = control.value as Record<string, boolean>;
  return Object.values(valor).some((v) => v) ? null : { sinRoles: true };
}

@Component({
  selector: 'app-usuario-form',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga, EtiquetaPipe],
  template: `
    <h1 class="h3 mb-3">{{ id() ? 'Editar usuario' : 'Nuevo usuario' }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate [hidden]="cargando()" style="max-width: 720px">
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label">Nombre de usuario *</label>
          <input class="form-control" formControlName="nombreUsuario" [class.is-invalid]="msg('nombreUsuario')" />
          <div class="invalid-feedback">{{ msg('nombreUsuario') }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label">Contraseña {{ id() ? '(dejar vacía para no cambiarla)' : '*' }}</label>
          <input type="password" class="form-control" formControlName="contrasena" autocomplete="new-password"
                 [class.is-invalid]="msg('contrasena')" />
          <div class="invalid-feedback">{{ msg('contrasena') }}</div>
        </div>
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
        <div class="col-md-6">
          <label class="form-label">Email *</label>
          <input type="email" class="form-control" formControlName="email" [class.is-invalid]="msg('email')" />
          <div class="invalid-feedback">{{ msg('email') }}</div>
        </div>
        @if (id()) {
          <div class="col-md-6 d-flex align-items-end">
            <div class="form-check">
              <input class="form-check-input" type="checkbox" id="activo" formControlName="activo" />
              <label class="form-check-label" for="activo">Activo (puede iniciar sesión)</label>
            </div>
          </div>
        }
        <div class="col-12" formGroupName="roles">
          <label class="form-label d-block">Roles *</label>
          @for (r of roles(); track r.id) {
            <div class="form-check">
              <input class="form-check-input" type="checkbox" [id]="'rol-' + r.id" [formControlName]="r.nombre" />
              <label class="form-check-label" [for]="'rol-' + r.id">
                {{ r.nombre | etiqueta }} <small class="text-secondary">— {{ r.descripcion }}</small>
              </label>
            </div>
          }
          @if (form.controls.roles.invalid && form.controls.roles.touched) {
            <div class="text-danger small">Debe asignar al menos un rol</div>
          }
          @if (esUnoMismo()) {
            <div class="form-text">No puede modificar sus propios roles ni desactivarse; debe hacerlo otro administrador.</div>
          }
        </div>
      </div>

      @if (errorGuardar()) {
        <div class="alert alert-danger mt-3">{{ errorGuardar() }}</div>
      }
      <div class="mt-4 d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">{{ guardando() ? 'Guardando...' : 'Guardar' }}</button>
        <a class="btn btn-outline-secondary" routerLink="/usuarios">Cancelar</a>
      </div>
    </form>
  `,
})
export class UsuarioForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly usuarioService = inject(UsuarioService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly id = input<string>();

  protected readonly roles = signal<Rol[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardar = signal<string | null>(null);
  protected readonly esUnoMismo = computed(() => !!this.id() && +this.id()! === this.auth.usuario()?.id);

  protected readonly form = this.fb.group({
    nombreUsuario: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
    contrasena: ['', [Validators.minLength(6), Validators.maxLength(72)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    apellido: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    activo: [true],
    roles: this.fb.group<Record<string, boolean>>({}, { validators: alMenosUnRol }),
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      // En el alta la contraseña es obligatoria
      this.form.controls.contrasena.addValidators(Validators.required);
    } else {
      this.form.controls.nombreUsuario.disable(); // el nombre de usuario no se cambia
    }

    this.usuarioService.roles().subscribe({
      next: (roles) => {
        // Primero se crean los controles (uno por rol) y después se muestran los checkboxes
        roles.forEach((r) => this.form.controls.roles.addControl(r.nombre, this.fb.control(false)));
        this.roles.set(roles);
        if (id) {
          this.cargarUsuario(+id);
        } else {
          this.cargando.set(false);
        }
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  private cargarUsuario(id: number): void {
    this.usuarioService.obtener(id).subscribe({
      next: (u) => {
        this.form.patchValue({ nombreUsuario: u.nombreUsuario, nombre: u.nombre, apellido: u.apellido, email: u.email, activo: u.activo });
        this.roles().forEach((r) => this.form.controls.roles.get(r.nombre)?.setValue(u.roles.includes(r.nombre)));
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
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
    const roles = Object.entries(v.roles).filter(([, marcado]) => marcado).map(([nombre]) => nombre);
    const id = this.id();
    const peticion = id
      ? this.usuarioService.actualizar(+id, {
          contrasena: v.contrasena || null, nombre: v.nombre, apellido: v.apellido, email: v.email, activo: v.activo, roles,
        })
      : this.usuarioService.crear({
          nombreUsuario: v.nombreUsuario, contrasena: v.contrasena, nombre: v.nombre, apellido: v.apellido, email: v.email, roles,
        });
    peticion.subscribe({
      next: () => this.router.navigate(['/usuarios']),
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
