package py.una.pol.biblioteca.libro;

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

/**
 * DTOs (Data Transfer Objects) de libros: los objetos que viajan como JSON entre frontend y backend.
 * Se separan de la entidad para no exponer la tabla tal cual y para agregar campos calculados (stock).
 * Se usan "records" de Java: clases inmutables cuyos campos se declaran en la cabecera.
 */
public final class LibroDtos {

    /** Constructor privado: esta clase solo agrupa records, no se instancia. */
    private LibroDtos() {
    }

    /**
     * Cuerpo JSON que llega al crear (POST) o modificar (PUT) un libro.
     * Las anotaciones de validación se verifican cuando el controller usa @Valid.
     *
     * @param isbn              obligatorio; solo dígitos, X y guiones, entre 10 y 17 caracteres.
     * @param titulo            obligatorio, hasta 200 caracteres.
     * @param autor             obligatorio, hasta 150 caracteres.
     * @param editorial         opcional.
     * @param anioPublicacion   opcional, entre 1000 y 2100.
     * @param genero            opcional.
     * @param idioma            opcional.
     * @param clasificacionCdd  obligatorio; número Dewey de 0 a 999.999 (3 enteros y 3 decimales).
     * @param altura            alto en cm (mínimo 0.1).
     * @param profundidad       ancho de la tapa en cm (mínimo 0.1).
     * @param grosor            grosor del lomo en cm (mínimo 0.1).
     * @param stockMinimo       cantidad mínima deseada de copias (0 o más).
     */
    public record LibroRequest(
            @NotBlank @Pattern(regexp = "[0-9Xx-]{10,17}", message = "debe ser un ISBN de 10 o 13 dígitos")
            String isbn,
            @NotBlank @Size(max = 200) String titulo,
            @NotBlank @Size(max = 150) String autor,
            @Size(max = 100) String editorial,
            @Min(1000) @Max(2100) Integer anioPublicacion,
            @Size(max = 50) String genero,
            @Size(max = 30) String idioma,
            @NotNull @DecimalMin("0") @DecimalMax("999.999") @Digits(integer = 3, fraction = 3)
            BigDecimal clasificacionCdd,
            @NotNull @DecimalMin(value = "0.1") @Digits(integer = 4, fraction = 2) BigDecimal altura,
            @NotNull @DecimalMin(value = "0.1") @Digits(integer = 4, fraction = 2) BigDecimal profundidad,
            @NotNull @DecimalMin(value = "0.1") @Digits(integer = 4, fraction = 2) BigDecimal grosor,
            @NotNull @Min(0) Integer stockMinimo) {
    }

    /**
     * JSON que devuelve la API para un libro: los datos de la entidad más el stock calculado.
     *
     * @param stockTotal       ejemplares no retirados.
     * @param stockDisponible  ejemplares en estado DISPONIBLE (se pueden prestar ahora).
     * @param bajoStockMinimo  true si stockTotal es menor que stockMinimo.
     */
    public record LibroResponse(
            Long id,
            String isbn,
            String titulo,
            String autor,
            String editorial,
            Integer anioPublicacion,
            String genero,
            String idioma,
            BigDecimal clasificacionCdd,
            BigDecimal altura,
            BigDecimal profundidad,
            BigDecimal grosor,
            int stockMinimo,
            long stockTotal,
            long stockDisponible,
            boolean bajoStockMinimo) {

        /** Fábrica: arma el DTO a partir de la entidad y los conteos de stock ya calculados. */
        public static LibroResponse de(Libro l, long stockTotal, long stockDisponible) {
            return new LibroResponse(l.getId(), l.getIsbn(), l.getTitulo(), l.getAutor(), l.getEditorial(),
                    l.getAnioPublicacion(), l.getGenero(), l.getIdioma(), l.getClasificacionCdd(), l.getAltura(),
                    l.getProfundidad(), l.getGrosor(), l.getStockMinimo(), stockTotal, stockDisponible,
                    stockTotal < l.getStockMinimo());
        }
    }
}
