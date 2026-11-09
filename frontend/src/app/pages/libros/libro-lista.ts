import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LibroService } from '../../core/api.services';
import { AuthService } from '../../core/auth.service';
import { ROLES } from '../../core/config';
import { mensajeError } from '../../core/errores';
import { Libro } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';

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
  private readonly libroService = inject(LibroService);
  private readonly auth = inject(AuthService);

  protected busqueda = '';
  protected readonly libros = signal<Libro[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly puedeEditar = computed(() => this.auth.tieneRol(ROLES.ADMIN, ROLES.INVENTARIO));

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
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
