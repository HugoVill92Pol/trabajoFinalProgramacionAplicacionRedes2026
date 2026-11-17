package py.una.pol.biblioteca.suscripcion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import py.una.pol.biblioteca.lector.Lector;
import py.una.pol.biblioteca.plan.Plan;

import java.time.LocalDate;

/**
 * Relación entre un lector y un plan durante un período pagado.
 * Los pagos se consultan con PagoRepository (relación 1:N desde Pago hacia Suscripción).
 */
@Entity
@Table(name = "suscripcion")
@Getter
@Setter
@NoArgsConstructor
public class Suscripcion {

    /** Clave primaria (columna id_suscripcion), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_suscripcion")
    private Long id;

    /** Lector suscripto. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lector")
    private Lector lector;

    /** Plan contratado (define precio, máximo de libros, días de préstamo y multa). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_plan")
    private Plan plan;

    /** Día en que comenzó la suscripción. */
    private LocalDate fechaInicio;

    /** Fecha hasta la cual está pagada (inclusive). */
    private LocalDate fechaVencimiento;

    /** ACTIVA o CANCELADA, guardado como texto. */
    @Enumerated(EnumType.STRING)
    private EstadoSuscripcion estado;

    /** Vigente = ACTIVA y todavía no venció. Es un valor calculado, no se guarda. */
    public boolean estaVigente(LocalDate hoy) {
        return estado == EstadoSuscripcion.ACTIVA && !fechaVencimiento.isBefore(hoy);
    }
}
