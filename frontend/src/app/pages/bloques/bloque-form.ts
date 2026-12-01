import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BloqueService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { EstadoCarga } from '../../shared/estado-carga';

/**
 * Formulario de bloque (rutas /bloques/nuevo y /bloques/:id/editar). Con :id carga y hace PUT; sin :id hace POST.
 * Trae valores por defecto razonables para las medidas de fila (90 × 30 × 25 cm, 3 filas).
 */
@Component({
  selector: 'app-bloque-form',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-3">{{ id() ? 'Editar bloque' : 'Nuevo bloque' }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate [hidden]="cargando()">
      <div class="row g-3">
        <div class="col-md-3">
          <label class="form-label">Código *</label>
          <input class="form-control" formControlName="codigo" placeholder="ej.: A1" [class.is-invalid]="msg('codigo')" />
          <div class="invalid-feedback">{{ msg('codigo') }}</div>
        </div>
        <div class="col-md-9">
          <label class="form-label">Ubicación física *</label>
          <input class="form-control" formControlName="ubicacion" placeholder="Piso, pasillo, estante"
                 [class.is-invalid]="msg('ubicacion')" />
          <div class="invalid-feedback">{{ msg('ubicacion') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">CDD inicio *</label>
          <input type="number" step="0.001" class="form-control" formControlName="cddInicio" [class.is-invalid]="msg('cddInicio')" />
          <div class="invalid-feedback">{{ msg('cddInicio') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">CDD fin *</label>
          <input type="number" step="0.001" class="form-control" formControlName="cddFin" [class.is-invalid]="msg('cddFin')" />
          <div class="invalid-feedback">{{ msg('cddFin') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Cantidad de filas *</label>
          <input type="number" class="form-control" formControlName="cantidadFilas" [class.is-invalid]="msg('cantidadFilas')" />
          <div class="invalid-feedback">{{ msg('cantidadFilas') }}</div>
        </div>
        <div class="col-md-3"></div>
        <div class="col-md-3">
          <label class="form-label">Largo de fila (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="anchuraFila" [class.is-invalid]="msg('anchuraFila')" />
          <div class="invalid-feedback">{{ msg('anchuraFila') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Altura de fila (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="alturaFila" [class.is-invalid]="msg('alturaFila')" />
          <div class="invalid-feedback">{{ msg('alturaFila') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Profundidad de fila (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="profundidadFila"
                 [class.is-invalid]="msg('profundidadFila')" />
          <div class="invalid-feedback">{{ msg('profundidadFila') }}</div>
        </div>
        @if (id()) {
          <div class="col-md-3 d-flex align-items-end">
            <div class="form-check">
              <input class="form-check-input" type="checkbox" id="activo" formControlName="activo" />
              <label class="form-check-label" for="activo">Activo</label>
            </div>
          </div>
        }
      </div>
      <p class="form-text mt-2">
        El rango CDD, las filas y sus dimensiones solo pueden cambiarse si el bloque no tiene ejemplares asignados.
      </p>

      @if (errorGuardar()) {
        <div class="alert alert-danger mt-3">{{ errorGuardar() }}</div>
      }
      <div class="mt-3 d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">{{ guardando() ? 'Guardando...' : 'Guardar' }}</button>
        <a class="btn btn-outline-secondary" [routerLink]="id() ? ['/bloques', id()] : ['/bloques']">Cancelar</a>
      </div>
    </form>
  `,
})
export class BloqueForm implements OnInit {
  /** Fábrica de formularios reactivos (los campos no aceptan null). */
  private readonly fb = inject(NonNullableFormBuilder);
  /** Servicio que llama a la API de bloques. */
  private readonly bloqueService = inject(BloqueService);
  /** Router de Angular, para navegar a otra pantalla por código. */
  private readonly router = inject(Router);

  /** Parámetro :id de la URL (llega solo gracias a withComponentInputBinding). Vacío = modo "nuevo"; con valor = modo "editar". */
  readonly id = input<string>();

  /** true mientras se esperan los datos del servidor (muestra el spinner). */
  protected readonly cargando = signal(false);
  /** Mensaje de error al cargar los datos, o null si no hubo error. */
  protected readonly error = signal<string | null>(null);
  /** true mientras se envía el formulario (deshabilita el botón Guardar). */
  protected readonly guardando = signal(false);
  /** Mensaje de error al guardar (ej. validación o regla de negocio del backend), o null. */
  protected readonly errorGuardar = signal<string | null>(null);

  /** Formulario reactivo: cada clave es un campo con [valor inicial, validadores]. */
  protected readonly form = this.fb.group({
    codigo: ['', [Validators.required, Validators.maxLength(10), Validators.pattern(/^[A-Za-z0-9-]+$/)]],
    ubicacion: ['', [Validators.required, Validators.maxLength(150)]],
    cddInicio: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(999.999)]),
    cddFin: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(999.999)]),
    // Medidas de cada fila en cm: largo (anchura), alto y fondo (profundidad).
    cantidadFilas: this.fb.control<number | null>(3, [Validators.required, Validators.min(1), Validators.max(50)]),
    anchuraFila: this.fb.control<number | null>(90, [Validators.required, Validators.min(1)]),
    alturaFila: this.fb.control<number | null>(30, [Validators.required, Validators.min(1)]),
    profundidadFila: this.fb.control<number | null>(25, [Validators.required, Validators.min(1)]),
    activo: [true], // checkbox; solo se usa al editar
  });

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.cargando.set(true);
      this.bloqueService.obtener(+id).subscribe({
        next: (b) => {
          this.form.patchValue(b); // copia al formulario los campos con el mismo nombre
          this.cargando.set(false);
        },
        error: (err) => {
          this.error.set(mensajeError(err));
          this.cargando.set(false);
        },
      });
    }
  }

  /** Mensaje de validación del campo indicado, para mostrar debajo del input. */
  protected msg(campo: string): string | null {
    return mensajeValidacion(this.form.get(campo));
  }

  /** Valida y envía: PUT si se edita, POST si es nuevo. Al terminar va al detalle del bloque. */
  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.errorGuardar.set(null);
    const datos = this.form.getRawValue() as never;
    const id = this.id();
    const peticion = id ? this.bloqueService.actualizar(+id, datos) : this.bloqueService.crear(datos);
    peticion.subscribe({
      next: (b) => this.router.navigate(['/bloques', b.id]),
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
