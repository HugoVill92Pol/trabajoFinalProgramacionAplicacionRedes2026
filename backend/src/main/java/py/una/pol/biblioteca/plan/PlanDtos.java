package py.una.pol.biblioteca.plan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class PlanDtos {

    private PlanDtos() {
    }

    public record PlanRequest(
            @NotBlank @Size(max = 50) String nombre,
            @NotNull @DecimalMin(value = "0.01", message = "debe ser mayor a 0") @Digits(integer = 10, fraction = 2)
            BigDecimal precioMensual,
            @NotNull @Min(1) Integer maxLibros,
            @NotNull @Min(1) Integer diasPrestamo,
            @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal multaPorDia,
            Boolean activo) {
    }

    public record PlanResponse(
            Long id,
            String nombre,
            BigDecimal precioMensual,
            int maxLibros,
            int diasPrestamo,
            BigDecimal multaPorDia,
            boolean activo) {

        public static PlanResponse de(Plan p) {
            return new PlanResponse(p.getId(), p.getNombre(), p.getPrecioMensual(), p.getMaxLibros(),
                    p.getDiasPrestamo(), p.getMultaPorDia(), p.isActivo());
        }
    }
}
