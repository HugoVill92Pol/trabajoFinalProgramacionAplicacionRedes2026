import { Pipe, PipeTransform } from '@angular/core';

/**
 * Diccionario código -> texto en castellano para mostrar en pantalla.
 * Incluye estados de ejemplar, motivos de no ubicación, roles, estados de suscripción/préstamo y medios de pago.
 * Record<string, string> = objeto cuyas claves y valores son strings.
 */
const TEXTOS: Record<string, string> = {
  PENDIENTE_UBICACION: 'Pendiente de ubicación',
  DISPONIBLE: 'Disponible',
  PRESTADO: 'Prestado',
  DANADO: 'Dañado',
  RETIRADO: 'Retirado',
  SIN_BLOQUE_PARA_CDD: 'No hay bloque para su CDD',
  SUPERA_ALTURA: 'Supera la altura de la fila',
  SUPERA_PROFUNDIDAD: 'Supera la profundidad de la fila',
  SIN_ESPACIO: 'Sin espacio libre en las filas',
  ADMINISTRADOR: 'Administrador',
  GESTOR_INVENTARIO: 'Gestor de inventario',
  GESTOR_MEMBRESIAS: 'Gestor de membresías',
  ACTIVA: 'Activa',
  CANCELADA: 'Cancelada',
  ACTIVO: 'Activo',
  DEVUELTO: 'Devuelto',
  EFECTIVO: 'Efectivo',
  TARJETA: 'Tarjeta',
  TRANSFERENCIA: 'Transferencia',
};

/**
 * Convierte los códigos de la API (ej.: PENDIENTE_UBICACION) en texto legible.
 * Un "pipe" transforma un valor dentro de la plantilla: {{ ejemplar.estado | etiqueta }}.
 */
@Pipe({ name: 'etiqueta' })
export class EtiquetaPipe implements PipeTransform {
  /** Devuelve el texto del diccionario; si el código no está, devuelve el código tal cual; si es vacío, ''. */
  transform(valor: string | null | undefined): string {
    return valor ? (TEXTOS[valor] ?? valor) : '';
  }
}

/**
 * Clase de color de Bootstrap para el estado de un ejemplar (se usa en los "badges").
 * Verde = disponible, azul = prestado, amarillo = dañado, celeste = pendiente, gris = retirado u otro.
 */
export function colorEstadoEjemplar(estado: string): string {
  switch (estado) {
    case 'DISPONIBLE':
      return 'text-bg-success';
    case 'PRESTADO':
      return 'text-bg-primary';
    case 'DANADO':
      return 'text-bg-warning';
    case 'PENDIENTE_UBICACION':
      return 'text-bg-info';
    default:
      return 'text-bg-secondary';
  }
}
