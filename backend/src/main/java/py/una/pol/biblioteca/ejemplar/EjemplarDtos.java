package py.una.pol.biblioteca.ejemplar;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public final class EjemplarDtos {

    private EjemplarDtos() {
    }

    /** Alta de ejemplares de un libro en una sola operación. */
    public record EjemplaresCrearRequest(@NotNull @Min(1) @Max(50) Integer cantidad) {
    }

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

        public static EjemplarResponse de(Ejemplar e) {
            return new EjemplarResponse(e.getId(), e.getCodigo(), e.getLibro().getId(), e.getLibro().getTitulo(),
                    e.getBloque() != null ? e.getBloque().getId() : null,
                    e.getBloque() != null ? e.getBloque().getCodigo() : null,
                    e.getFila(), e.getEstado(), e.getMotivoSinUbicar(), e.getFechaIngreso());
        }
    }

    /** Resultado de "Ubicar pendientes". */
    public record ResultadoUbicacion(int ubicados, List<EjemplarResponse> siguenPendientes) {
    }
}
