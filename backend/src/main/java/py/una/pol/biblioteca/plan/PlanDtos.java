package py.una.pol.biblioteca.plan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** DTOs (JSON de entrada/salida) de planes. */
public final class PlanDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private PlanDtos() {
    }

    /**
     * Cuerpo para crear/modificar un plan.
     *
     * @param precioMensual mayor a 0.
     * @param maxLibros     al menos 1.
     * @param diasPrestamo  al menos 1.
     * @param multaPorDia   0 o más.
     * @param activo        opcional; null = no cambiar.
     */
    public record PlanRequest(
            @NotBlank @Size(max = 50) String nombre,
            @NotNull @DecimalMin(value = "0.01", message = "debe ser mayor a 0") @Digits(integer = 10, fraction = 2)
            BigDecimal precioMensual,
            @NotNull @Min(1) Integer maxLibros,
            @NotNull @Min(1) Integer diasPrestamo,
            @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal multaPorDia,
            Boolean activo) {
    }

    /** JSON de un plan (mismos campos que la entidad). */
    public record PlanResponse(
            Long id,
            String nombre,
            BigDecimal precioMensual,
            int maxLibros,
            int diasPrestamo,
            BigDecimal multaPorDia,
            boolean activo) {

        /** Fábrica: arma el DTO desde la entidad. */
        public static PlanResponse de(Plan p) {
            return new PlanResponse(p.getId(), p.getNombre(), p.getPrecioMensual(), p.getMaxLibros(),
                    p.getDiasPrestamo(), p.getMultaPorDia(), p.isActivo());
        }
    }
}
