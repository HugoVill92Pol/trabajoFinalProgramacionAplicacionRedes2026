import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ROLES } from '../core/config';
import { EtiquetaPipe } from '../shared/etiquetas';

/**
 * Estructura común de las pantallas internas: barra de navegación con menús según el rol.
 * Las páginas hijas (Libros, Lectores...) se dibujan en el <router-outlet /> del <main>.
 *
 * Sintaxis de plantilla usada:
 *  - @if (cond) { ... }: muestra el bloque solo si la condición es verdadera.
 *  - @for (x of lista; track x) { ... }: repite el bloque por cada elemento.
 *  - routerLink: navega sin recargar la página; routerLinkActive marca el menú actual.
 *  - {{ valor | etiqueta }}: el pipe "etiqueta" traduce el código del rol a un texto legible.
 */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, EtiquetaPipe],
  template: `
    <!-- Barra superior: cada grupo de menús se muestra solo si el usuario tiene el rol -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
      <div class="container-fluid">
        <a class="navbar-brand" routerLink="/panel">📚 Biblioteca</a>
        <ul class="navbar-nav me-auto">
          <li class="nav-item"><a class="nav-link" routerLink="/panel" routerLinkActive="active">Panel</a></li>
          @if (inventario() || membresias()) {
            <li class="nav-item"><a class="nav-link" routerLink="/libros" routerLinkActive="active">Libros</a></li>
          }
          @if (inventario()) {
            <li class="nav-item"><a class="nav-link" routerLink="/bloques" routerLinkActive="active">Bloques</a></li>
            <li class="nav-item">
              <a class="nav-link" routerLink="/ejemplares/pendientes" routerLinkActive="active">Pendientes</a>
            </li>
          }
          @if (membresias()) {
            <li class="nav-item"><a class="nav-link" routerLink="/lectores" routerLinkActive="active">Lectores</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/planes" routerLinkActive="active">Planes</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/prestamos" routerLinkActive="active">Préstamos</a></li>
          }
          @if (admin()) {
            <li class="nav-item"><a class="nav-link" routerLink="/usuarios" routerLinkActive="active">Usuarios</a></li>
          }
        </ul>
        <!-- Nombre del usuario logueado y sus roles -->
        <span class="navbar-text me-3 small">
          {{ auth.usuario()?.nombre }} {{ auth.usuario()?.apellido }}
          @for (r of auth.usuario()?.roles ?? []; track r) {
            <span class="badge text-bg-secondary ms-1">{{ r | etiqueta }}</span>
          }
        </span>
        <button class="btn btn-outline-light btn-sm" type="button" (click)="auth.logout()">Salir</button>
      </div>
    </nav>
    <main class="container py-4">
      <router-outlet />
    </main>
  `,
})
export class Shell {
  /** Servicio de sesión: da el usuario actual y el logout. "protected" para poder usarlo en la plantilla. */
  protected readonly auth = inject(AuthService);

  // Signals calculados que deciden qué menús se ven (se recalculan si cambia la sesión).
  /** ¿Es administrador? -> menú Usuarios. */
  protected readonly admin = computed(() => this.auth.tieneRol(ROLES.ADMIN));
  /** ¿Admin o gestor de inventario? -> menús Bloques y Pendientes (y Libros). */
  protected readonly inventario = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));
  /** ¿Admin o gestor de membresías? -> menús Lectores, Planes y Préstamos (y Libros). */
  protected readonly membresias = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.MEMBRESIAS));
}
