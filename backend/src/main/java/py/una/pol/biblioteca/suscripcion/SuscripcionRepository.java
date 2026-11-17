package py.una.pol.biblioteca.suscripcion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla suscripcion (Spring Data JPA genera la implementación). */
public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    /** ¿Alguna suscripción usa este plan? (impide eliminar el plan). */
    boolean existsByPlanId(Long planId);

    /** ¿El lector tiene alguna suscripción? (impide eliminar el lector). */
    boolean existsByLectorId(Long lectorId);

    /** La suscripción ACTIVA del lector (hay como máximo una, lo garantiza un índice único en la BD). */
    Optional<Suscripcion> findByLectorIdAndEstado(Long lectorId, EstadoSuscripcion estado);

    /** Historial de suscripciones de un lector, la más reciente primero. */
    List<Suscripcion> findByLectorIdOrderByFechaInicioDescIdDesc(Long lectorId);

    /** Cuántas suscripciones están vigentes hoy (activas y sin vencer). Para el panel. */
    @Query("select count(s) from Suscripcion s where s.estado = 'ACTIVA' and s.fechaVencimiento >= :hoy")
    long contarVigentes(LocalDate hoy);
}
