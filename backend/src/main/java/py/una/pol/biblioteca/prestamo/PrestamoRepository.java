package py.una.pol.biblioteca.prestamo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    boolean existsByLectorId(Long lectorId);

    long countByLectorIdAndEstado(Long lectorId, EstadoPrestamo estado);

    /** ¿El lector tiene préstamos activos con la fecha prevista ya pasada? */
    boolean existsByLectorIdAndEstadoAndFechaDevolucionPrevistaBefore(Long lectorId, EstadoPrestamo estado,
                                                                       LocalDate fecha);

    List<Prestamo> findAllByOrderByFechaPrestamoDescIdDesc();

    List<Prestamo> findByEstadoOrderByFechaPrestamoDescIdDesc(EstadoPrestamo estado);

    List<Prestamo> findByEstadoAndFechaDevolucionPrevistaBeforeOrderByFechaDevolucionPrevistaAsc(
            EstadoPrestamo estado, LocalDate fecha);

    List<Prestamo> findByLectorIdOrderByFechaPrestamoDescIdDesc(Long lectorId);

    long countByEstado(EstadoPrestamo estado);

    long countByEstadoAndFechaDevolucionPrevistaBefore(EstadoPrestamo estado, LocalDate fecha);
}
