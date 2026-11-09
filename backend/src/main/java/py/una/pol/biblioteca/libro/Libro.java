package py.una.pol.biblioteca.libro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * La obra (título). Se registra una sola vez aunque haya varias copias (Ejemplar).
 * Las dimensiones están acá porque todas las copias de un libro miden lo mismo.
 * El stock no se guarda: se calcula contando sus ejemplares.
 */
@Entity
@Table(name = "libro")
@Getter
@Setter
@NoArgsConstructor
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_libro")
    private Long id;

    private String isbn;

    private String titulo;

    private String autor;

    private String editorial;

    private Integer anioPublicacion;

    private String genero;

    private String idioma;

    /** Clasificación Decimal de Dewey (000.000 a 999.999). Define en qué bloque va. */
    private BigDecimal clasificacionCdd;

    /** Alto del libro (cm): debe ser menor o igual al alto de la fila. */
    private BigDecimal altura;

    /** Ancho de la tapa (cm): lo que ocupa hacia el fondo del estante; debe caber en la profundidad de la fila. */
    private BigDecimal profundidad;

    /** Grosor del lomo (cm): lo que ocupa cada ejemplar a lo largo de la fila. */
    private BigDecimal grosor;

    private int stockMinimo;
}
