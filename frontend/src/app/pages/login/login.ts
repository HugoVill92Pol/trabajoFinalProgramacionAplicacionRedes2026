import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensajeError, mensajeValidacion } from '../../core/errores';

/**
 * Pantalla de inicio de sesión (ruta /login).
 * Usa un formulario reactivo: los campos se definen en el código (form) y se enlazan
 * a los <input> con formControlName. Al enviar, llama a AuthService.login y, si sale bien, va al panel.
 */
@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  template: `
    <div class="container" style="max-width: 420px; margin-top: 10vh">
      <div class="card shadow-sm">
        <div class="card-body p-4">
          <h1 class="h4 mb-1 text-center">📚 Biblioteca</h1>
          <p class="text-secondary text-center mb-4">Ingrese con su usuario del personal</p>

          @if (expirada()) {
            <div class="alert alert-warning py-2">Su sesión expiró. Ingrese nuevamente.</div>
          }
          @if (error()) {
            <div class="alert alert-danger py-2">{{ error() }}</div>
          }

          <!-- [formGroup] enlaza el formulario; (ngSubmit) llama a ingresar() al presionar Ingresar o Enter.
               [class.is-invalid] pinta el campo en rojo si msg() devuelve un error. -->
          <form [formGroup]="form" (ngSubmit)="ingresar()" novalidate>
            <div class="mb-3">
              <label class="form-label" for="usuario">Usuario</label>
              <input id="usuario" class="form-control" formControlName="nombreUsuario" autocomplete="username"
                     [class.is-invalid]="msg('nombreUsuario')" />
              <div class="invalid-feedback">{{ msg('nombreUsuario') }}</div>
            </div>
            <div class="mb-3">
              <label class="form-label" for="contrasena">Contraseña</label>
              <input id="contrasena" type="password" class="form-control" formControlName="contrasena"
                     autocomplete="current-password" [class.is-invalid]="msg('contrasena')" />
              <div class="invalid-feedback">{{ msg('contrasena') }}</div>
            </div>
            <button class="btn btn-primary w-100" type="submit" [disabled]="enviando()">
              @if (enviando()) {
                <span class="spinner-border spinner-border-sm me-2"></span>
              }
              Ingresar
            </button>
          </form>
        </div>
      </div>
    </div>
  `,
})
export class Login {
  /** Servicio de sesión (hace el POST de login y guarda el token). */
  private readonly auth = inject(AuthService);
  /** Para navegar al panel después de ingresar. */
  private readonly router = inject(Router);
  /** Fábrica de formularios; "NonNullable" hace que los campos vuelvan a '' (y no null) al resetear. */
  private readonly fb = inject(NonNullableFormBuilder);

  /** Parámetro ?expirada=1 de la URL (lo pone el interceptor al recibir un 401). */
  readonly expirada = input<string>();

  /** true mientras se espera la respuesta del login (deshabilita el botón y muestra el spinner). */
  protected readonly enviando = signal(false);
  /** Mensaje de error del login (ej "Usuario o contraseña incorrectos"), o null. */
  protected readonly error = signal<string | null>(null);

  /** Formulario con sus dos campos, ambos obligatorios (Validators.required). */
  protected readonly form = this.fb.group({
    nombreUsuario: ['', Validators.required],
    contrasena: ['', Validators.required],
  });

  /** Mensaje de validación del campo indicado (para mostrar debajo del input). */
  protected msg(campo: string): string | null {
    return mensajeValidacion(this.form.get(campo));
  }

  /** Se ejecuta al enviar el formulario. */
  protected ingresar(): void {
    if (this.form.invalid) {
      // Marca todos los campos como "tocados" para que se muestren los errores, y no envía nada.
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.error.set(null);
    // Desestructuración: saca los dos valores del formulario en variables con el mismo nombre.
    const { nombreUsuario, contrasena } = this.form.getRawValue();
    // subscribe dispara la petición; next = salió bien, error = falló.
    this.auth.login(nombreUsuario, contrasena).subscribe({
      next: () => this.router.navigate(['/panel']),
      error: (err) => {
        this.error.set(mensajeError(err));
        this.enviando.set(false);
      },
    });
  }
}
