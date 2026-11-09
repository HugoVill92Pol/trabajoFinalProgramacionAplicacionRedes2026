package py.una.pol.biblioteca.ejemplar;

import java.util.EnumSet;
import java.util.Set;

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

    /** Estados que ocupan espacio en una fila. */
    public static final Set<EstadoEjemplar> OCUPAN_ESPACIO = EnumSet.of(DISPONIBLE, PRESTADO, DANADO);
}
