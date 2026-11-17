package py.una.pol.biblioteca.prestamo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Acceso a la tabla prestamo. Las consultas se derivan del nombre del método, por ejemplo:
 * findByEstadoAndFechaDevolucionPrevistaBefore... = WHERE estado = ? AND fecha_devolucion_prevista < ?
 */
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** ¿El lector tiene algún préstamo (historial)? Impide eliminarlo. */
    boolean existsByLectorId(Long lectorId);

    /** Cuántos préstamos del lector están en ese estado (ej ACTIVO, para el límite maxLibros del plan). */
    long countByLectorIdAndEstado(Long lectorId, EstadoPrestamo estado);

    /** ¿El lector tiene préstamos activos con la fecha prevista ya pasada? */
    boolean existsByLectorIdAndEstadoAndFechaDevolucionPrevistaBefore(Long lectorId, EstadoPrestamo estado,
                                                                       LocalDate fecha);

    /** Todos los préstamos, del más reciente al más antiguo. */
    List<Prestamo> findAllByOrderByFechaPrestamoDescIdDesc();

    /** Préstamos en un estado, del más reciente al más antiguo. */
    List<Prestamo> findByEstadoOrderByFechaPrestamoDescIdDesc(EstadoPrestamo estado);

    /** Préstamos en un estado con fecha prevista anterior a la dada (vencidos), el más atrasado primero. */
    List<Prestamo> findByEstadoAndFechaDevolucionPrevistaBeforeOrderByFechaDevolucionPrevistaAsc(
            EstadoPrestamo estado, LocalDate fecha);

    /** Historial de préstamos de un lector. */
    List<Prestamo> findByLectorIdOrderByFechaPrestamoDescIdDesc(Long lectorId);

    /** Cuenta préstamos en un estado (para el panel). */
    long countByEstado(EstadoPrestamo estado);

    /** Cuenta préstamos vencidos (para el panel). */
    long countByEstadoAndFechaDevolucionPrevistaBefore(EstadoPrestamo estado, LocalDate fecha);
}
