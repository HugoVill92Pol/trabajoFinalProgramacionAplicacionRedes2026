package py.una.pol.biblioteca.prestamo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTOs (JSON de entrada/salida) de préstamos. */
public final class PrestamoDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private PrestamoDtos() {
    }

    /** El ejemplar se identifica por su código (el que se lee del código de barras en el mostrador). */
    public record PrestamoRequest(@NotNull Long lectorId, @NotBlank String ejemplarCodigo) {
    }

    /** Cuerpo de la devolución. @param volvioDanado true si el ejemplar volvió roto. */
    public record DevolucionRequest(boolean volvioDanado) {
    }

    /** Filtro del listado: activos (incluye vencidos), solo vencidos o devueltos. */
    public enum FiltroPrestamo {
        ACTIVO, VENCIDO, DEVUELTO
    }

    /**
     * JSON de un préstamo, con datos del lector, ejemplar y libro ya incluidos.
     *
     * @param multa       multa cobrada (solo distinta de 0 una vez devuelto con retraso).
     * @param vencido     calculado: activo y con fecha prevista pasada.
     * @param diasRetraso calculado: días de atraso hasta la devolución real o, si sigue activo, hasta hoy.
     */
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

        /**
         * Fábrica: arma el DTO desde la entidad.
         * @param hoy fecha actual, para calcular "vencido" y los días de retraso de los activos.
         */
        public static PrestamoResponse de(Prestamo p, LocalDate hoy) {
            var l = p.getLector();
            var e = p.getEjemplar();
            // referencia: fecha contra la que se mide el retraso (devolución real si ya volvió; si no, hoy).
            LocalDate referencia = p.getFechaDevolucionReal() != null ? p.getFechaDevolucionReal() : hoy;
            return new PrestamoResponse(p.getId(), l.getId(), l.getNombre() + " " + l.getApellido(),
                    l.getNumeroSocio(), e.getId(), e.getCodigo(), e.getLibro().getTitulo(), p.getFechaPrestamo(),
                    p.getFechaDevolucionPrevista(), p.getFechaDevolucionReal(), p.getMultaPorDia(), p.getMulta(),
                    p.getEstado(), p.estaVencido(hoy), p.diasRetraso(referencia));
        }
    }
}
