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

    /** Clave primaria (columna id_bloque), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bloque")
    private Long id;

    /** Identificador alfanumérico visible, por ejemplo "A1". */
    private String codigo;

    /** Descripción de dónde está físicamente (ej "Planta baja, pasillo 2"). */
    private String ubicacion;

    /** Primer número CDD (Dewey) que guarda este bloque (inclusive). */
    private BigDecimal cddInicio;

    /** Último número CDD que guarda este bloque (inclusive). Los rangos de bloques activos no se superponen. */
    private BigDecimal cddFin;

    /** Cuántas filas (estantes) tiene el bloque; todas tienen las mismas medidas. */
    private int cantidadFilas;

    /** Largo de cada fila (cm): espacio para poner libros uno al lado del otro. */
    private BigDecimal anchuraFila;

    /** Alto de cada fila (cm): altura máxima de los libros que caben. */
    private BigDecimal alturaFila;

    /** Profundidad de cada fila (cm): ancho de tapa máximo de los libros que caben. */
    private BigDecimal profundidadFila;

    /** Si es false, el bloque no recibe ejemplares nuevos ni cuenta para la superposición de rangos. */
    private boolean activo = true;

    /** ¿La clasificación CDD cae dentro del rango [cddInicio, cddFin] de este bloque? */
    public boolean contieneCdd(BigDecimal cdd) {
        return cdd.compareTo(cddInicio) >= 0 && cdd.compareTo(cddFin) <= 0;
    }
}
