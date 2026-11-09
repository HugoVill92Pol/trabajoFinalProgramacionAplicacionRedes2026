package py.una.pol.biblioteca.bloque;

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
 * Sector de la biblioteca formado por filas iguales, que guarda los libros de un rango CDD.
 * El espacio ocupado/libre de cada fila no se guarda: se calcula a partir de sus ejemplares.
 */
@Entity
@Table(name = "bloque")
@Getter
@Setter
@NoArgsConstructor
public class Bloque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bloque")
    private Long id;

    /** Identificador alfanumérico visible, por ejemplo "A1". */
    private String codigo;

    private String ubicacion;

    private BigDecimal cddInicio;

    private BigDecimal cddFin;

    private int cantidadFilas;

    /** Largo de cada fila (cm): espacio para poner libros uno al lado del otro. */
    private BigDecimal anchuraFila;

    /** Alto de cada fila (cm): altura máxima de los libros que caben. */
    private BigDecimal alturaFila;

    /** Profundidad de cada fila (cm): ancho de tapa máximo de los libros que caben. */
    private BigDecimal profundidadFila;

    private boolean activo = true;

    public boolean contieneCdd(BigDecimal cdd) {
        return cdd.compareTo(cddInicio) >= 0 && cdd.compareTo(cddFin) <= 0;
    }
}
