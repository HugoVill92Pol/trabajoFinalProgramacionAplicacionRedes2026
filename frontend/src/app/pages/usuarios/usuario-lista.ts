import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UsuarioService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { mensajeError } from '../../core/errores';
import { Usuario } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

/** Lista de usuarios del sistema (ruta /usuarios). Solo administrador. */
@Component({
  selector: 'app-usuario-lista',
  imports: [RouterLink, EstadoCarga, EtiquetaPipe],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Usuarios del sistema</h1>
      <a class="btn btn-primary" routerLink="/usuarios/nuevo">+ Nuevo usuario</a>
    </div>
    @if (errorAccion()) { <div class="alert alert-danger">{{ errorAccion() }}</div> }
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table align-middle">
        <thead><tr><th>Usuario</th><th>Nombre</th><th>Email</th><th>Roles</th><th>Estado</th><th></th></tr></thead>
        <tbody>
          @for (u of usuarios(); track u.id) {
            <tr [class.text-secondary]="!u.activo">
              <td>{{ u.nombreUsuario }} @if (u.id === auth.usuario()?.id) { <span class="badge text-bg-info">vos</span> }</td>
              <td>{{ u.nombre }} {{ u.apellido }}</td>
              <td>{{ u.email }}</td>
              <td>
                @for (r of u.roles; track r) { <span class="badge text-bg-secondary me-1">{{ r | etiqueta }}</span> }
              </td>
              <td>
                @if (u.activo) { <span class="badge text-bg-success">Activo</span> }
                @else { <span class="badge text-bg-secondary">Inactivo</span> }
              </td>
              <td class="text-end text-nowrap">
                <a class="btn btn-sm btn-outline-primary" [routerLink]="['/usuarios', u.id, 'editar']">Editar</a>
                <button class="btn btn-sm btn-outline-danger ms-1" type="button" (click)="eliminar(u)">Eliminar</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class UsuarioLista implements OnInit {
  /** Servicio que llama a la API de usuarios y roles. */
  private readonly usuarioService = inject(UsuarioService);
  /** Servicio de sesión: usuario logueado y sus roles. */
  protected readonly auth = inject(AuthService);

  /** Usuarios que se muestran en la tabla. */
  protected readonly usuarios = signal<Usuario[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** Mensaje de error de una acción (eliminar, devolver, etc.), o null. */
  protected readonly errorAccion = signal<string | null>(null);

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
  private cargar(): void {
    this.usuarioService.listar().subscribe({
      next: (u) => {
        this.usuarios.set(u);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  /** Elimina el usuario (previa confirmación) y recarga. El backend impide eliminarse a uno mismo o al último admin. */
  protected eliminar(u: Usuario): void {
    if (!confirm(`¿Eliminar al usuario ${u.nombreUsuario}?`)) return;
    this.errorAccion.set(null);
    this.usuarioService.eliminar(u.id).subscribe({
      next: () => this.cargar(),
      error: (err) => this.errorAccion.set(mensajeError(err)),
    });
  }
}
