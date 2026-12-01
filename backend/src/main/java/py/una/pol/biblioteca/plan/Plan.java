package py.una.pol.biblioteca.plan;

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

/** Condiciones de una suscripción: precio, máximo de libros, días de préstamo y multa por día de retraso. */
@Entity
@Table(name = "plan")
@Getter
@Setter
@NoArgsConstructor
public class Plan {

    /** Clave primaria (columna id_plan), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan")
    private Long id;

    /** Nombre del plan (único), ej "Básico", "Premium". */
    private String nombre;

    /** Precio por mes; el monto de un pago = precioMensual × meses pagados. */
    private BigDecimal precioMensual;

    /** Máximo de préstamos activos simultáneos que puede tener un lector con este plan. */
    private int maxLibros;

    /** Días que dura un préstamo; define la fecha de devolución prevista. */
    private int diasPrestamo;

    /** Multa que se cobra por cada día de retraso en la devolución. */
    private BigDecimal multaPorDia;

    /** Si es false, el plan no se ofrece para suscripciones nuevas. */
    private boolean activo = true;
}
