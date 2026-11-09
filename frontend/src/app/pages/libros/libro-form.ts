import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LibroService } from '../../core/api.services';
import { mensajeError, mensajeValidacion } from '../../core/errores';
import { EstadoCarga } from '../../shared/estado-carga';

/** Alta y edición de libro (si la ruta tiene :id, es edición). */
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
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly libroService = inject(LibroService);
  private readonly router = inject(Router);

  /** Parámetro :id de la ruta (vacío en el alta). */
  readonly id = input<string>();

  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly guardando = signal(false);
  protected readonly errorGuardar = signal<string | null>(null);

  protected readonly form = this.fb.group({
    isbn: ['', [Validators.required, Validators.pattern(/^[0-9Xx-]{10,17}$/)]],
    titulo: ['', [Validators.required, Validators.maxLength(200)]],
    autor: ['', [Validators.required, Validators.maxLength(150)]],
    editorial: [''],
    anioPublicacion: this.fb.control<number | null>(null, [Validators.min(1000), Validators.max(2100)]),
    genero: [''],
    idioma: [''],
    clasificacionCdd: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(999.999)]),
    altura: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    profundidad: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    grosor: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.1)]),
    stockMinimo: this.fb.control<number | null>(1, [Validators.required, Validators.min(0)]),
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.cargando.set(true);
      this.libroService.obtener(+id).subscribe({
        next: (l) => {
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
    const datos = this.form.getRawValue() as never;
    const id = this.id();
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
