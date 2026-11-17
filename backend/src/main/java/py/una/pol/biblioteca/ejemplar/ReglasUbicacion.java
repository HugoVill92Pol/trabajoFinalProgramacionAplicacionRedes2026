package py.una.pol.biblioteca.ejemplar;

import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.libro.Libro;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Regla de ubicación de un ejemplar, escrita como función pura (no accede a la base de datos),
 * para poder probarla con tests unitarios simples.
 *
 * Un ejemplar cabe en una fila si:
 *   altura del libro      <= alturaFila
 *   profundidad del libro <= profundidadFila
 *   grosor del libro      <= espacio libre de la fila (anchuraFila - espacio ocupado)
 * Se elige la primera fila (1, 2, 3...) donde quepa.
 */
public final class ReglasUbicacion {

    /** Constructor privado: solo tiene métodos estáticos, no se instancia. */
    private ReglasUbicacion() {
    }

    /**
     * Resultado: o una fila (ubicado) o un motivo (no ubicado).
     *
     * @param fila   número de fila elegida, o null si no se pudo ubicar.
     * @param motivo por qué no se ubicó, o null si se ubicó.
     */
    public record Resultado(Integer fila, MotivoSinUbicar motivo) {

        /** Crea un resultado "ubicado en la fila N". */
        public static Resultado enFila(int fila) {
            return new Resultado(fila, null);
        }

        /** Crea un resultado "no ubicado" con su motivo. */
        public static Resultado sinUbicar(MotivoSinUbicar motivo) {
            return new Resultado(null, motivo);
        }

        /** true si se encontró fila. */
        public boolean ubicado() {
            return fila != null;
        }
    }

    /**
     * Decide en qué fila va un ejemplar. Las comprobaciones se hacen en orden y se devuelve el primer motivo que falla.
     *
     * @param libro          libro del ejemplar a ubicar
     * @param bloque         bloque que corresponde a su CDD, o null si no hay ninguno
     * @param ocupadoPorFila espacio ocupado (cm) por número de fila; las filas sin entrada están vacías
     */
    public static Resultado ubicar(Libro libro, Bloque bloque, Map<Integer, BigDecimal> ocupadoPorFila) {
        if (bloque == null) {
            return Resultado.sinUbicar(MotivoSinUbicar.SIN_BLOQUE_PARA_CDD);
        }
        if (libro.getAltura().compareTo(bloque.getAlturaFila()) > 0) {
            return Resultado.sinUbicar(MotivoSinUbicar.SUPERA_ALTURA);
        }
        if (libro.getProfundidad().compareTo(bloque.getProfundidadFila()) > 0) {
            return Resultado.sinUbicar(MotivoSinUbicar.SUPERA_PROFUNDIDAD);
        }
        for (int fila = 1; fila <= bloque.getCantidadFilas(); fila++) {
            // ocupado: lo que ya usan otros ejemplares en esta fila (0 si está vacía).
            BigDecimal ocupado = ocupadoPorFila.getOrDefault(fila, BigDecimal.ZERO);
            // libre: lo que queda del largo de la fila.
            BigDecimal libre = bloque.getAnchuraFila().subtract(ocupado);
            if (libro.getGrosor().compareTo(libre) <= 0) { // ¿el lomo entra en el espacio libre?
                return Resultado.enFila(fila);
            }
        }
        return Resultado.sinUbicar(MotivoSinUbicar.SIN_ESPACIO);
    }
}
