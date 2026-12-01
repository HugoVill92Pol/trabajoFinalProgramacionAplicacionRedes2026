package py.una.pol.biblioteca.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acceso a la tabla plan (Spring Data JPA genera la implementación). */
public interface PlanRepository extends JpaRepository<Plan, Long> {

    /** ¿Ya hay un plan con ese nombre? (al crear). */
    boolean existsByNombreIgnoreCase(String nombre);

    /** ¿Hay OTRO plan con ese nombre? (al editar). */
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    /** Todos los planes por nombre. */
    List<Plan> findAllByOrderByNombreAsc();

    /** Solo los planes activos (WHERE activo = true), por nombre. */
    List<Plan> findByActivoTrueOrderByNombreAsc();
}
