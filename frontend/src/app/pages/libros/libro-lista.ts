import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LibroService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { ROLES } from '../../core/config';
import { mensajeError } from '../../core/errores';
import { Libro } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

/**
 * Lista de libros con buscador (ruta /libros). Muestra el stock calculado de cada libro.
 * El botón "Nuevo libro" solo aparece si el usuario puede editar (inventario).
 */
@Component({
  selector: 'app-libro-lista',
  imports: [RouterLink, FormsModule, EstadoCarga],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Libros</h1>
      @if (puedeEditar()) {
        <a class="btn btn-primary" routerLink="/libros/nuevo">+ Nuevo libro</a>
      }
    </div>

    <form class="input-group mb-3" (ngSubmit)="cargar()">
      <input class="form-control" placeholder="Buscar por título, autor o ISBN" name="q" [(ngModel)]="busqueda" />
      <button class="btn btn-outline-secondary" type="submit">Buscar</button>
    </form>

    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      @if (libros().length === 0) {
        <p class="text-secondary">No se encontraron libros.</p>
      } @else {
        <table class="table table-hover align-middle">
          <thead>
            <tr><th>Título</th><th>Autor</th><th>ISBN</th><th>CDD</th><th class="text-end">Disponibles / Total</th></tr>
          </thead>
          <tbody>
            @for (l of libros(); track l.id) {
              <tr>
                <td><a [routerLink]="['/libros', l.id]">{{ l.titulo }}</a></td>
                <td>{{ l.autor }}</td>
                <td>{{ l.isbn }}</td>
                <td>{{ l.clasificacionCdd }}</td>
                <td class="text-end">
                  {{ l.stockDisponible }} / {{ l.stockTotal }}
                  @if (l.bajoStockMinimo) {
                    <span class="badge text-bg-danger ms-1" title="Stock menor al mínimo ({{ l.stockMinimo }})">bajo stock</span>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    }
  `,
})
export class LibroLista implements OnInit {
  /** Servicio que llama a la API de libros. */
  private readonly libroService = inject(LibroService);
  /** Servicio de sesión: usuario logueado y sus roles. */
  private readonly auth = inject(AuthService);

  /** Texto escrito en el buscador (enlazado al input con [(ngModel)]). */
  protected busqueda = '';
  /** Libros que se muestran en la tabla. */
  protected readonly libros = signal<Libro[]>([]);
  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(true);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** true si el usuario puede modificar (admin o gestor de inventario); oculta los botones si no. */
  protected readonly puedeEditar = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    this.cargar();
  }

  /** Pide los datos al backend y los guarda en los signals (se reutiliza para refrescar tras una acción). */
  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    // Si busqueda está vacía, el backend devuelve todos los libros.
    this.libroService.listar(this.busqueda.trim()).subscribe({
      next: (l) => {
        this.libros.set(l);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }
}
