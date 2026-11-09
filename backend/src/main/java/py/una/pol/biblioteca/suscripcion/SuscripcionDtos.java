package py.una.pol.biblioteca.suscripcion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class SuscripcionDtos {

    private SuscripcionDtos() {
    }

    /** Crear suscripción junto con su primer pago. */
    public record SuscripcionCrearRequest(
            @NotNull Long lectorId,
            @NotNull Long planId,
            @NotNull @Min(1) @Max(12) Integer meses,
            @NotNull MedioPago medioPago) {
    }

    /** Pago de renovación. El monto lo calcula el sistema. */
    public record PagoRequest(
            @NotNull @Min(1) @Max(12) Integer meses,
            @NotNull MedioPago medioPago) {
    }

    public record PagoResponse(Long id, LocalDate fechaPago, int meses, BigDecimal monto, MedioPago medioPago) {

        public static PagoResponse de(Pago p) {
            return new PagoResponse(p.getId(), p.getFechaPago(), p.getMeses(), p.getMonto(), p.getMedioPago());
        }
    }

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
