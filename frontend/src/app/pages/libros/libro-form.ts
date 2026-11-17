import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LibroService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { EstadoCarga } from '../../shared/estado-carga';

/** Alta y edición de libro (si la ruta tiene :id, es edición). */
/**
 * Formulario de libro (rutas /libros/nuevo y /libros/:id/editar).
 * El mismo componente sirve para crear y editar: si la URL trae :id, carga el libro y hace PUT; si no, hace POST.
 * Las validaciones del formulario repiten las del backend (LibroRequest) para avisar antes de enviar.
 */
@Component({
  selector: 'app-libro-form',
  imports: [ReactiveFormsModule, RouterLink, EstadoCarga],
  template: `
    <h1 class="h3 mb-3">{{ id() ? 'Editar libro' : 'Nuevo libro' }}</h1>
    <app-estado-carga [cargando]="cargando()" [error]="error()" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate [hidden]="cargando()">
      <div class="row g-3">
        <div class="col-md-4">
          <label class="form-label">ISBN *</label>
          <input class="form-control" formControlName="isbn" [class.is-invalid]="msg('isbn')" />
          <div class="invalid-feedback">{{ msg('isbn') }}</div>
        </div>
        <div class="col-md-8">
          <label class="form-label">Título *</label>
          <input class="form-control" formControlName="titulo" [class.is-invalid]="msg('titulo')" />
          <div class="invalid-feedback">{{ msg('titulo') }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label">Autor *</label>
          <input class="form-control" formControlName="autor" [class.is-invalid]="msg('autor')" />
          <div class="invalid-feedback">{{ msg('autor') }}</div>
        </div>
        <div class="col-md-6">
          <label class="form-label">Editorial</label>
          <input class="form-control" formControlName="editorial" />
        </div>
        <div class="col-md-3">
          <label class="form-label">Año</label>
          <input type="number" class="form-control" formControlName="anioPublicacion" [class.is-invalid]="msg('anioPublicacion')" />
          <div class="invalid-feedback">{{ msg('anioPublicacion') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Género</label>
          <input class="form-control" formControlName="genero" />
        </div>
        <div class="col-md-3">
          <label class="form-label">Idioma</label>
          <input class="form-control" formControlName="idioma" />
        </div>
        <div class="col-md-3">
          <label class="form-label">Clasificación CDD *</label>
          <input type="number" step="0.001" class="form-control" formControlName="clasificacionCdd"
                 placeholder="ej.: 863.000" [class.is-invalid]="msg('clasificacionCdd')" />
          <div class="invalid-feedback">{{ msg('clasificacionCdd') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Altura (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="altura" [class.is-invalid]="msg('altura')" />
          <div class="invalid-feedback">{{ msg('altura') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Profundidad / ancho de tapa (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="profundidad" [class.is-invalid]="msg('profundidad')" />
          <div class="invalid-feedback">{{ msg('profundidad') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Grosor del lomo (cm) *</label>
          <input type="number" step="0.01" class="form-control" formControlName="grosor" [class.is-invalid]="msg('grosor')" />
          <div class="invalid-feedback">{{ msg('grosor') }}</div>
        </div>
        <div class="col-md-3">
          <label class="form-label">Stock mínimo *</label>
          <input type="number" class="form-control" formControlName="stockMinimo" [class.is-invalid]="msg('stockMinimo')" />
          <div class="invalid-feedback">{{ msg('stockMinimo') }}</div>
        </div>
      </div>

      @if (errorGuardar()) {
        <div class="alert alert-danger mt-3">{{ errorGuardar() }}</div>
      }
      <div class="mt-4 d-flex gap-2">
        <button class="btn btn-primary" type="submit" [disabled]="guardando()">
          {{ guardando() ? 'Guardando...' : 'Guardar' }}
        </button>
        <a class="btn btn-outline-secondary" [routerLink]="id() ? ['/libros', id()] : ['/libros']">Cancelar</a>
      </div>
    </form>
  `,
})
export class LibroForm implements OnInit {
  /** Fábrica de formularios reactivos (los campos no aceptan null). */
  private readonly fb = inject(NonNullableFormBuilder);
  /** Servicio que llama a la API de libros. */
  private readonly libroService = inject(LibroService);
  /** Router de Angular, para navegar a otra pantalla por código. */
  private readonly router = inject(Router);

  /** Parámetro :id de la ruta (vacío en el alta). Llega solo gracias a withComponentInputBinding. */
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
    isbn: ['', [Validators.required, Validators.pattern(/^[0-9Xx-]{10,17}$/)]],
    titulo: ['', [Validators.required, Validators.maxLength(200)]],
    autor: ['', [Validators.required, Validators.maxLength(150)]],
    editorial: [''],
    // fb.control<number | null>: campos numéricos que pueden empezar vacíos (null).
    anioPublicacion: this.fb.control<number | null>(null, [Validators.min(1000), Validators.max(2100)]),
    genero: [''],
    idioma: [''],
    clasificacionCdd: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(999.999)]),
    altura: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    profundidad: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    grosor: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    stockMinimo: this.fb.control<number | null>(1, [Validators.required, Validators.min(0)]),
  });

  /** Ciclo de vida de Angular: se ejecuta una vez, al mostrarse la pantalla. Aquí se cargan los datos iniciales. */
  ngOnInit(): void {
    const id = this.id();
    if (id) { // modo edición: traer el libro y rellenar el formulario
      this.cargando.set(true);
      this.libroService.obtener(+id).subscribe({
        next: (l) => {
          // patchValue copia al formulario los campos que coinciden por nombre.
          // "...l" = todos los campos del libro; los opcionales null se pasan a '' para los inputs de texto.
          this.form.patchValue({ ...l, editorial: l.editorial ?? '', genero: l.genero ?? '', idioma: l.idioma ?? '' });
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

  /** Valida y envía el formulario: PUT si se está editando, POST si es nuevo. Al terminar va al detalle del libro. */
  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.errorGuardar.set(null);
    // datos: valores del formulario. "as never" evita que TypeScript se queje porque los números pueden ser null.
    const datos = this.form.getRawValue() as never;
    const id = this.id();
    // peticion: el Observable a ejecutar según el modo (todavía no se envía hasta el subscribe).
    const peticion = id ? this.libroService.actualizar(+id, datos) : this.libroService.crear(datos);
    peticion.subscribe({
      next: (l) => this.router.navigate(['/libros', l.id]),
      error: (err) => {
        this.errorGuardar.set(mensajeError(err));
        this.guardando.set(false);
      },
    });
  }
}
