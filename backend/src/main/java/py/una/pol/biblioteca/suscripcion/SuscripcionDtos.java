package py.una.pol.biblioteca.suscripcion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** DTOs (JSON de entrada/salida) de suscripciones y pagos. */
public final class SuscripcionDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private SuscripcionDtos() {
    }

    /**
     * Crear suscripción junto con su primer pago.
     *
     * @param meses     meses pagados por adelantado (1 a 12).
     * @param medioPago forma de pago.
     */
    public record SuscripcionCrearRequest(
            @NotNull Long lectorId,
            @NotNull Long planId,
            @NotNull @Min(1) @Max(12) Integer meses,
            @NotNull MedioPago medioPago) {
    }

    /** Pago de renovación. El monto lo calcula el sistema. @param meses meses a agregar (1 a 12). */
    public record PagoRequest(
            @NotNull @Min(1) @Max(12) Integer meses,
            @NotNull MedioPago medioPago) {
    }

    /** JSON de un pago. */
    public record PagoResponse(Long id, LocalDate fechaPago, int meses, BigDecimal monto, MedioPago medioPago) {

        /** Fábrica: arma el DTO desde la entidad. */
        public static PagoResponse de(Pago p) {
            return new PagoResponse(p.getId(), p.getFechaPago(), p.getMeses(), p.getMonto(), p.getMedioPago());
        }
    }

    /**
     * JSON de una suscripción con su historial de pagos.
     *
     * @param vigente calculado: ACTIVA y fecha de vencimiento >= hoy.
     * @param pagos   pagos realizados, del más reciente al más antiguo.
     */
    public record SuscripcionResponse(
            Long id,
            Long lectorId,
            String lectorNombre,
            Long planId,
            String planNombre,
            LocalDate fechaInicio,
            LocalDate fechaVencimiento,
            EstadoSuscripcion estado,
            boolean vigente,
            List<PagoResponse> pagos) {
    }
}
