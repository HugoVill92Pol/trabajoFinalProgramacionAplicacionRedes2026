package py.una.pol.biblioteca.ejemplar;

import java.util.EnumSet;
import java.util.Set;

/**
 * Estados posibles de un ejemplar (copia física). Se guarda en la base como texto (nombre del enum).
 * Transiciones permitidas (las controla la clase Ejemplar):
 *   PENDIENTE_UBICACION -> DISPONIBLE (al ubicarlo) | RETIRADO
 *   DISPONIBLE          -> PRESTADO | DANADO
 *   PRESTADO            -> DISPONIBLE | DANADO (si volvió dañado)
 *   DANADO              -> RETIRADO
 *   RETIRADO            (estado final)
 */
public enum EstadoEjemplar {
    /** Registrado pero sin lugar en un bloque. No se puede prestar. */
    PENDIENTE_UBICACION,
    /** Ubicado en un bloque y fila. Se puede prestar. */
    DISPONIBLE,
    /** En manos de un lector. Conserva su bloque y fila para reservar el lugar. */
    PRESTADO,
    /** Sigue en su fila ocupando espacio, pero no se puede prestar. */
    DANADO,
    /** Dado de baja del inventario. Estado final. */
    RETIRADO;

    /**
     * Estados que ocupan espacio en una fila. Se usa para calcular el espacio ocupado de cada fila
     * (un ejemplar prestado sigue "reservando" su lugar). EnumSet es un Set optimizado para enums.
     */
    public static final Set<EstadoEjemplar> OCUPAN_ESPACIO = EnumSet.of(DISPONIBLE, PRESTADO, DANADO);
}
