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

import java.math.BigDecimal;
import java.time.LocalDate;

/** Pago de una suscripción. Los pagos no se modifican ni se eliminan. */
@Entity
@Table(name = "pago")
@Getter
@Setter
@NoArgsConstructor
public class Pago {

    /** Clave primaria (columna id_pago), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Long id;

    /** Suscripción a la que corresponde el pago (muchos pagos -> una suscripción). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_suscripcion")
    private Suscripcion suscripcion;

    /** Día en que se registró el pago. */
    private LocalDate fechaPago;

    /** Cantidad de meses que cubre este pago (se suman a la fecha de vencimiento). */
    private int meses;

    /** Calculado por el sistema: meses × precio mensual del plan. */
    private BigDecimal monto;

    /** Forma de pago, guardada como texto. */
    @Enumerated(EnumType.STRING)
    private MedioPago medioPago;
}
