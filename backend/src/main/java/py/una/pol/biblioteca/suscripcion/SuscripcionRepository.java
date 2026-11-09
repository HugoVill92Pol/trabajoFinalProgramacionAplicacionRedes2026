package py.una.pol.biblioteca.suscripcion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    boolean existsByPlanId(Long planId);

    boolean existsByLectorId(Long lectorId);

    /** La suscripción ACTIVA del lector (hay como máximo una, lo garantiza un índice único en la BD). */
    Optional<Suscripcion> findByLectorIdAndEstado(Long lectorId, EstadoSuscripcion estado);

    List<Suscripcion> findByLectorIdOrderByFechaInicioDescIdDesc(Long lectorId);

    @Query("select count(s) from Suscripcion s where s.estado = 'ACTIVA' and s.fechaVencimiento >= :hoy")
    long contarVigentes(LocalDate hoy);
}
