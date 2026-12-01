import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl } from '@angular/forms';
import { ApiError } from './modelos';

/**
 * Convierte un error HTTP en un mensaje legible para el usuario (usa el JSON uniforme de la API).
 * El backend siempre responde los errores con la forma {@link ApiError}
 * (lo arma GlobalExceptionHandler.java), por eso se puede leer err.error.mensaje.
 *
 * @param err el error que llega al callback "error" de un subscribe.
 */
export function mensajeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    // status 0 = la petición ni siquiera llegó (backend apagado, CORS, sin red).
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor. Verifique que el backend esté levantado.';
    }
    /** Cuerpo de la respuesta de error, con la forma definida por el backend. */
    const api = err.error as ApiError | null;
    if (api && api.mensaje) {
      // detalle: errores de validación campo por campo, ej "email: formato inválido; nombre: obligatorio".
      const detalle = (api.errores ?? []).map((e) => `${e.campo}: ${e.mensaje}`).join('; ');
      return detalle ? `${api.mensaje} (${detalle})` : api.mensaje;
    }
    return `Error ${err.status}`;
  }
  return 'Error inesperado';
}

/**
 * Mensaje de validación de un campo de formulario, o null si es válido o todavía no se tocó.
 * Se usa en las plantillas debajo de cada input para mostrar el error.
 *
 * @param control el campo del formulario reactivo (form.get('nombre')).
 */
export function mensajeValidacion(control: AbstractControl | null): string | null {
  // "touched" = el usuario ya entró y salió del campo; así no se muestran errores antes de escribir.
  if (!control || !control.invalid || !control.touched) {
    return null;
  }
  /** Objeto con los validadores que fallaron, ej: { required: true } o { minlength: { requiredLength: 3, ... } }. */
  const e = control.errors ?? {};
  if (e['required']) return 'Campo obligatorio';
  if (e['email']) return 'Email inválido';
  if (e['minlength']) return `Mínimo ${e['minlength'].requiredLength} caracteres`;
  if (e['maxlength']) return `Máximo ${e['maxlength'].requiredLength} caracteres`;
  if (e['min']) return `Debe ser mayor o igual a ${e['min'].min}`;
  if (e['max']) return `Debe ser menor o igual a ${e['max'].max}`;
  if (e['pattern']) return 'Formato inválido';
  return 'Valor inválido';
}
