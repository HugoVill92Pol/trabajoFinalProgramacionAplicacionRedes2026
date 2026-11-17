import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UsuarioService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { Rol } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/**
 * Validador personalizado: al menos un rol marcado.
 * Recibe el grupo de checkboxes; devuelve null si es válido o un objeto de error ({ sinRoles: true }) si no.
 */
function alMenosUnRol(control: AbstractControl): ValidationErrors | null {
  const valor = control.value as Record<string, boolean>; // ej { ADMINISTRADOR: true, GESTOR_INVENTARIO: false }
  return Object.values(valor).some((v) => v) ? null : { sinRoles: true };
}

/**
 * Formulario de usuario del sistema (rutas /usuarios/nuevo y /usuarios/:id/editar). Solo administrador.
 * Los roles se eligen con checkboxes generados dinámicamente a partir de GET /api/roles.
 * Al editar: el nombre de usuario no se cambia y la contraseña es opcional (vacía = no se modifica).
 */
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
  /** Fábrica de formularios reactivos (los campos no aceptan null). */
  private readonly fb = inject(NonNullableFormBuilder);
  /** Servicio que llama a la API de usuarios y roles. */
  private readonly usuarioService = inject(UsuarioService);
  /** Servicio de sesión: usuario logueado y sus roles. */
  private readonly auth = inject(AuthService);
  /** Router de Angular, para navegar a otra pantalla por código. */
  private readonly router = inject(Router);

  /** Parámetro :id de la URL (llega solo gracias a withComponentInputBinding). Vacío = modo "nuevo"; con valor = modo "editar". */
  readonly id = input<string>();

  /** Roles disponibles (uno por checkbox). */
  protected readonly roles = signal<Rol[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** true mientras se envía el formulario (deshabilita el botón Guardar). */
  protected readonly guardando = signal(false);
  /** Mensaje de error al guardar (ej. validación o regla de negocio del backend), o null. */
  protected readonly errorGuardar = signal<string | null>(null);
  /**
   * true si se está editando el propio usuario logueado. La plantilla lo usa para bloquear
   * roles y "activo" (el backend tampoco permite cambiarse los roles ni desactivarse).
   */
  protected readonly esUnoMismo = computed(() => !!this.id() && +this.id()! === this.auth.usuario()?.id);

  /** Formulario reactivo: cada clave es un campo con [valor inicial, validadores]. */
  protected readonly form = this.fb.group({
    nombreUsuario: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
    contrasena: ['', [Validators.minLength(6), Validators.maxLength(72)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    apellido: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    activo: [true],
    // roles: sub-formulario { NOMBRE_ROL: true/false }; arranca vacío y se llena al llegar los roles.
    roles: this.fb.group<Record<string, boolean>>({}, { validators: alMenosUnRol }),
  });

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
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

  /** Trae el usuario a editar, rellena el formulario y marca los checkboxes de sus roles. */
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

  /** Mensaje de validación del campo indicado, para mostrar debajo del input. */
  protected msg(campo: string): string | null {
    return mensajeValidacion(this.form.get(campo));
  }

  /** Valida y envía: PUT si se edita, POST si es nuevo. Al terminar vuelve a la lista de usuarios. */
  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.errorGuardar.set(null);
    const v = this.form.getRawValue();
    // roles: convierte { ADMINISTRADOR: true, GESTOR_INVENTARIO: false } en ["ADMINISTRADOR"].
    const roles = Object.entries(v.roles).filter(([, marcado]) => marcado).map(([nombre]) => nombre);
    const id = this.id();
    const peticion = id
      ? this.usuarioService.actualizar(+id, {
          // contraseña vacía -> null: el backend entiende "no cambiar la contraseña".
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
