import { Pipe, PipeTransform } from '@angular/core';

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

/** Convierte los códigos de la API (ej.: PENDIENTE_UBICACION) en texto legible. */
@Pipe({ name: 'etiqueta' })
export class EtiquetaPipe implements PipeTransform {
  transform(valor: string | null | undefined): string {
    return valor ? (TEXTOS[valor] ?? valor) : '';
  }
}

/** Clase de color de Bootstrap para el estado de un ejemplar. */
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
