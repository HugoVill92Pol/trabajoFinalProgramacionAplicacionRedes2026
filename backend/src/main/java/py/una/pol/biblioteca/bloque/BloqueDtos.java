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

/** DTOs (JSON de entrada/salida) de bloques. */
public final class BloqueDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private BloqueDtos() {
    }

    /**
     * Cuerpo para crear/modificar un bloque.
     *
     * @param codigo          código visible (ej "A1"), hasta 10 letras/números/guiones.
     * @param ubicacion       descripción del lugar físico.
     * @param cddInicio       inicio del rango Dewey (0 a 999.999).
     * @param cddFin          fin del rango Dewey (debe ser >= cddInicio, lo valida el service).
     * @param cantidadFilas   entre 1 y 50 filas.
     * @param anchuraFila     largo de cada fila en cm.
     * @param alturaFila      alto de cada fila en cm.
     * @param profundidadFila fondo de cada fila en cm.
     * @param activo          opcional; null = no cambiar (al crear siempre queda activo).
     */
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

    /**
     * Ocupación calculada de una fila.
     *
     * @param numero             número de fila (1..cantidadFilas).
     * @param espacioOcupado     suma de los grosores de los ejemplares en la fila (cm).
     * @param espacioLibre       anchuraFila - espacioOcupado (cm).
     * @param cantidadEjemplares cuántos ejemplares hay en la fila.
     */
    public record FilaResponse(int numero, BigDecimal espacioOcupado, BigDecimal espacioLibre, long cantidadEjemplares) {
    }

    /**
     * JSON de un bloque con su ocupación.
     *
     * @param cantidadEjemplares total de ejemplares en todas las filas.
     * @param lleno              true si ninguna fila tiene espacio libre.
     * @param filas              detalle de ocupación fila por fila.
     */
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
