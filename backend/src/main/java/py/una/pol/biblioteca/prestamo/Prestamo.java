package py.una.pol.biblioteca.prestamo;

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
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.ejemplar.Ejemplar;
import py.una.pol.biblioteca.lector.Lector;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Préstamo de un ejemplar a un lector. Los préstamos no se eliminan. */
@Entity
@Table(name = "prestamo")
@Getter
@Setter
@NoArgsConstructor
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestamo")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lector")
    private Lector lector;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ejemplar")
    private Ejemplar ejemplar;

    private LocalDate fechaPrestamo;

    private LocalDate fechaDevolucionPrevista;

    private LocalDate fechaDevolucionReal;

    /** Copia de la multa del plan al momento del préstamo: si el plan cambia, este préstamo no se ve afectado. */
    private BigDecimal multaPorDia;

    private BigDecimal multa = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private EstadoPrestamo estado;

    /** Vencido = sigue activo y ya pasó la fecha prevista. Valor calculado. */
    public boolean estaVencido(LocalDate hoy) {
        return estado == EstadoPrestamo.ACTIVO && fechaDevolucionPrevista.isBefore(hoy);
    }

    /** Días de atraso a la fecha indicada (0 si no hay atraso). */
    public long diasRetraso(LocalDate fecha) {
        return Math.max(0, ChronoUnit.DAYS.between(fechaDevolucionPrevista, fecha));
    }

    /** Registra la devolución y calcula la multa: días de retraso × multa por día. */
    public void registrarDevolucion(LocalDate hoy, boolean volvioDanado) {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new ReglaNegocioException("El préstamo ya fue devuelto");
        }
        this.fechaDevolucionReal = hoy;
        this.multa = multaPorDia.multiply(BigDecimal.valueOf(diasRetraso(hoy)));
        this.estado = EstadoPrestamo.DEVUELTO;
        ejemplar.devolver(volvioDanado);
    }
}
