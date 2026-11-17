package py.una.pol.biblioteca.ejemplar;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/** DTOs (JSON de entrada/salida) de ejemplares. */
public final class EjemplarDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private EjemplarDtos() {
    }

    /** Alta de ejemplares de un libro en una sola operación. @param cantidad entre 1 y 50 copias. */
    public record EjemplaresCrearRequest(@NotNull @Min(1) @Max(50) Integer cantidad) {
    }

    /**
     * JSON de un ejemplar. Incluye datos "aplanados" del libro y del bloque (id, título, código)
     * para que el frontend no tenga que hacer otra petición.
     *
     * @param bloqueId        null si no está ubicado.
     * @param fila            null si no está ubicado.
     * @param motivoSinUbicar solo si está PENDIENTE_UBICACION.
     */
    public record EjemplarResponse(
            Long id,
            String codigo,
            Long libroId,
            String libroTitulo,
            Long bloqueId,
            String bloqueCodigo,
            Integer fila,
            EstadoEjemplar estado,
            MotivoSinUbicar motivoSinUbicar,
            LocalDate fechaIngreso) {

        /** Fábrica: arma el DTO desde la entidad (cuidando que el bloque puede ser null). */
        public static EjemplarResponse de(Ejemplar e) {
            return new EjemplarResponse(e.getId(), e.getCodigo(), e.getLibro().getId(), e.getLibro().getTitulo(),
                    e.getBloque() != null ? e.getBloque().getId() : null,
                    e.getBloque() != null ? e.getBloque().getCodigo() : null,
                    e.getFila(), e.getEstado(), e.getMotivoSinUbicar(), e.getFechaIngreso());
        }
    }

    /**
     * Resultado de "Ubicar pendientes".
     *
     * @param ubicados         cuántos se ubicaron.
     * @param siguenPendientes los que siguen sin lugar (con su motivo).
     */
    public record ResultadoUbicacion(int ubicados, List<EjemplarResponse> siguenPendientes) {
    }
}
