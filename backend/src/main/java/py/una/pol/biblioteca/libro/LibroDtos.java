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

public final class LibroDtos {

    private LibroDtos() {
    }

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

        public static LibroResponse de(Libro l, long stockTotal, long stockDisponible) {
            return new LibroResponse(l.getId(), l.getIsbn(), l.getTitulo(), l.getAutor(), l.getEditorial(),
                    l.getAnioPublicacion(), l.getGenero(), l.getIdioma(), l.getClasificacionCdd(), l.getAltura(),
                    l.getProfundidad(), l.getGrosor(), l.getStockMinimo(), stockTotal, stockDisponible,
                    stockTotal < l.getStockMinimo());
        }
    }
}
