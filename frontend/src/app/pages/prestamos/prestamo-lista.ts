import { CurrencyPipe } from '@angular/common';
import { Component, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FiltroPrestamo, PrestamoService } from '../../core/api.services';
import { mensajeError } from '../../core/errores';
import { Prestamo } from '../../core/modelos';
import { EstadoCarga } from '../../shared/estado-carga';
import { EtiquetaPipe } from '../../shared/etiquetas';

@Component({
  selector: 'app-prestamo-lista',
  imports: [RouterLink, EstadoCarga, EtiquetaPipe, CurrencyPipe],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h1 class="h3 mb-0">Préstamos</h1>
      <a class="btn btn-primary" routerLink="/prestamos/nuevo">+ Nuevo préstamo</a>
    </div>

    <ul class="nav nav-pills mb-3">
      @for (f of filtros; track f.valor) {
        <li class="nav-item">
          <button class="nav-link" type="button" [class.active]="filtroActual() === f.valor" (click)="cambiarFiltro(f.valor)">
            {{ f.texto }}
          </button>
        </li>
      }
    </ul>

    @if (mensaje()) { <div class="alert alert-info">{{ mensaje() }}</div> }
    @if (errorAccion()) { <div class="alert alert-danger">{{ errorAccion() }}</div> }
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    @if (!cargando() && !error()) {
      <table class="table align-middle">
        <thead>
          <tr><th>Lector</th><th>Libro / ejemplar</th><th>Prestado</th><th>Devolver hasta</th><th>Estado</th>
            <th class="text-end">Multa</th><th></th></tr>
        </thead>
        <tbody>
          @for (p of prestamos(); track p.id) {
            <tr [class.table-danger]="p.vencido">
              <td><a [routerLink]="['/lectores', p.lectorId]">{{ p.lectorNombre }}</a><br /><small class="text-secondary">{{ p.numeroSocio }}</small></td>
              <td>{{ p.libroTitulo }}<br /><small class="text-secondary">{{ p.ejemplarCodigo }}</small></td>
              <td>{{ p.fechaPrestamo }}</td>
              <td>
                {{ p.fechaDevolucionPrevista }}
                @if (p.vencido) { <br /><span class="badge text-bg-danger">Vencido ({{ p.diasRetraso }} días)</span> }
              </td>
              <td>{{ p.estado | etiqueta }} @if (p.fechaDevolucionReal) { <br /><small>{{ p.fechaDevolucionReal }}</small> }</td>
              <td class="text-end">
                @if (p.estado === 'DEVUELTO') {
                  {{ p.multa | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}
                } @else if (p.vencido) {
                  <small class="text-danger">≈ {{ p.diasRetraso * p.multaPorDia | currency: 'PYG' : 'symbol-narrow' : '1.0-0' }}</small>
                }
              </td>
              <td class="text-end text-nowrap">
                @if (p.estado === 'ACTIVO') {
                  <button class="btn btn-sm btn-success" (click)="devolver(p, false)" [disabled]="procesando()">Devolver</button>
                  <button class="btn btn-sm btn-outline-warning ms-1" (click)="devolver(p, true)" [disabled]="procesando()">Devolver dañado</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="text-secondary">No hay préstamos para este filtro.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class PrestamoLista implements OnInit {
  private readonly prestamoService = inject(PrestamoService);

  /** Parámetro ?filtro= de la URL (por ejemplo desde el panel). */
  readonly filtro = input<FiltroPrestamo>('');

  protected readonly filtros: { valor: FiltroPrestamo; texto: string }[] = [
    { valor: 'ACTIVO', texto: 'Activos' },
    { valor: 'VENCIDO', texto: 'Vencidos' },
    { valor: 'DEVUELTO', texto: 'Devueltos' },
    { valor: '', texto: 'Todos' },
  ];

  protected readonly filtroActual = signal<FiltroPrestamo>('ACTIVO');
  protected readonly prestamos = signal<Prestamo[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly procesando = signal(false);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly errorAccion = signal<string | null>(null);

  ngOnInit(): void {
    this.filtroActual.set(this.filtro() || 'ACTIVO');
    this.cargar();
  }

  protected cambiarFiltro(f: FiltroPrestamo): void {
    this.filtroActual.set(f);
    this.mensaje.set(null);
    this.errorAccion.set(null);
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.prestamoService.listar(this.filtroActual()).subscribe({
      next: (p) => {
        this.prestamos.set(p);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected devolver(p: Prestamo, danado: boolean): void {
    const texto = danado ? '¿Registrar la devolución indicando que el ejemplar volvió DAÑADO?' : '¿Registrar la devolución?';
    if (!confirm(texto)) return;
    this.procesando.set(true);
    this.mensaje.set(null);
    this.errorAccion.set(null);
    this.prestamoService.devolver(p.id, danado).subscribe({
      next: (r) => {
        this.mensaje.set(r.multa > 0
          ? `Devolución registrada con ${r.diasRetraso} día(s) de retraso. Multa: Gs. ${r.multa.toLocaleString('es-PY')}.`
          : 'Devolución registrada sin multa.');
        this.procesando.set(false);
        this.cargar();
      },
      error: (err) => {
        this.errorAccion.set(mensajeError(err));
        this.procesando.set(false);
      },
    });
  }
}
