package py.una.pol.biblioteca.ejemplar;

/** Por qué un ejemplar no se pudo ubicar en un bloque. */
public enum MotivoSinUbicar {
    /** Ningún bloque activo cubre la clasificación CDD del libro. */
    SIN_BLOQUE_PARA_CDD,
    /** El libro es más alto que las filas del bloque. */
    SUPERA_ALTURA,
    /** El ancho de tapa del libro supera la profundidad de las filas. */
    SUPERA_PROFUNDIDAD,
    /** Ninguna fila tiene espacio libre suficiente para el grosor del libro. */
    SIN_ESPACIO
}
