package py.una.pol.biblioteca.prestamo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class PrestamoDtos {

    private PrestamoDtos() {
    }

    /** El ejemplar se identifica por su código (el que se lee del código de barras en el mostrador). */
    public record PrestamoRequest(@NotNull Long lectorId, @NotBlank String ejemplarCodigo) {
    }

    public record DevolucionRequest(boolean volvioDanado) {
    }

    /** Filtro del listado: activos (incluye vencidos), solo vencidos o devueltos. */
    public enum FiltroPrestamo {
        ACTIVO, VENCIDO, DEVUELTO
    }

    public record PrestamoResponse(
            Long id,
            Long lectorId,
            String lectorNombre,
            String numeroSocio,
            Long ejemplarId,
            String ejemplarCodigo,
            String libroTitulo,
            LocalDate fechaPrestamo,
            LocalDate fechaDevolucionPrevista,
            LocalDate fechaDevolucionReal,
            BigDecimal multaPorDia,
            BigDecimal multa,
            EstadoPrestamo estado,
            boolean vencido,
            long diasRetraso) {

        public static PrestamoResponse de(Prestamo p, LocalDate hoy) {
            var l = p.getLector();
            var e = p.getEjemplar();
            LocalDate referencia = p.getFechaDevolucionReal() != null ? p.getFechaDevolucionReal() : hoy;
            return new PrestamoResponse(p.getId(), l.getId(), l.getNombre() + " " + l.getApellido(),
                    l.getNumeroSocio(), e.getId(), e.getCodigo(), e.getLibro().getTitulo(), p.getFechaPrestamo(),
                    p.getFechaDevolucionPrevista(), p.getFechaDevolucionReal(), p.getMultaPorDia(), p.getMulta(),
                    p.getEstado(), p.estaVencido(hoy), p.diasRetraso(referencia));
        }
    }
}
