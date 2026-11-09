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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan")
    private Long id;

    private String nombre;

    private BigDecimal precioMensual;

    private int maxLibros;

    private int diasPrestamo;

    private BigDecimal multaPorDia;

    private boolean activo = true;
}
