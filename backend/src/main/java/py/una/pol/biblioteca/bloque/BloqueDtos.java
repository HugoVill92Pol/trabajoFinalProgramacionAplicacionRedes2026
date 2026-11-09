package py.una.pol.biblioteca.bloque;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class BloqueDtos {

    private BloqueDtos() {
    }

    public record BloqueRequest(
            @NotBlank @Size(max = 10) @Pattern(regexp = "[A-Za-z0-9-]+", message = "solo letras, números o guiones")
            String codigo,
            @NotBlank @Size(max = 150) String ubicacion,
            @NotNull @DecimalMin("0") @DecimalMax("999.999") @Digits(integer = 3, fraction = 3) BigDecimal cddInicio,
            @NotNull @DecimalMin("0") @DecimalMax("999.999") @Digits(integer = 3, fraction = 3) BigDecimal cddFin,
            @NotNull @Min(1) @Max(50) Integer cantidadFilas,
            @NotNull @DecimalMin("1") @Digits(integer = 4, fraction = 2) BigDecimal anchuraFila,
            @NotNull @DecimalMin("1") @Digits(integer = 4, fraction = 2) BigDecimal alturaFila,
            @NotNull @DecimalMin("1") @Digits(integer = 4, fraction = 2) BigDecimal profundidadFila,
            Boolean activo) {
    }

    /** Ocupación calculada de una fila. */
    public record FilaResponse(int numero, BigDecimal espacioOcupado, BigDecimal espacioLibre, long cantidadEjemplares) {
    }

    public record BloqueResponse(
            Long id,
            String codigo,
            String ubicacion,
            BigDecimal cddInicio,
            BigDecimal cddFin,
            int cantidadFilas,
            BigDecimal anchuraFila,
            BigDecimal alturaFila,
            BigDecimal profundidadFila,
            boolean activo,
            long cantidadEjemplares,
            boolean lleno,
            List<FilaResponse> filas) {
    }
}
