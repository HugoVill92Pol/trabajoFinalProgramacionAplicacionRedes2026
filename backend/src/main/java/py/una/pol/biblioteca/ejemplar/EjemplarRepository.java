package py.una.pol.biblioteca.ejemplar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla ejemplar. Spring Data JPA genera las consultas a partir del nombre del método:
 * findBy... = buscar, existsBy... = ¿existe?, countBy... = contar, OrderBy...Asc = ordenar.
 */
public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {

    /** Busca un ejemplar por su código (al registrar un préstamo se escribe el código). */
    Optional<Ejemplar> findByCodigoIgnoreCase(String codigo);

    /** Ejemplares de un libro, ordenados por código. */
    List<Ejemplar> findByLibroIdOrderByCodigoAsc(Long libroId);

    /** Ejemplares en un estado, del más antiguo al más nuevo (así los pendientes se ubican por orden de llegada). */
    List<Ejemplar> findByEstadoOrderByFechaIngresoAscIdAsc(EstadoEjemplar estado);

    /** Todos los ejemplares ordenados por código. */
    List<Ejemplar> findAllByOrderByCodigoAsc();

    /** ¿El libro tiene algún ejemplar registrado (en cualquier estado)? */
    boolean existsByLibroId(Long libroId);

    /** ¿El libro tiene ejemplares ubicados en algún bloque? */
    boolean existsByLibroIdAndBloqueIsNotNull(Long libroId);

    /** Cuenta ejemplares del libro cuyo estado NO es el indicado (ej: no retirados = stock total). */
    long countByLibroIdAndEstadoNot(Long libroId, EstadoEjemplar estado);

    /** Cuenta ejemplares del libro en un estado (ej: DISPONIBLE = stock disponible). */
    long countByLibroIdAndEstado(Long libroId, EstadoEjemplar estado);

    /** Cuenta ejemplares en un estado en toda la biblioteca (ej: pendientes, para el panel). */
    long countByEstado(EstadoEjemplar estado);

    /** Cantidad de ejemplares asignados al bloque (en cualquier estado que tenga bloque). */
    long countByBloqueId(Long bloqueId);

    /**
     * Espacio ocupado y cantidad de ejemplares por fila de un bloque.
     * Cada fila del resultado es: [numeroFila (Integer), sumaGrosor (BigDecimal), cantidad (Long)].
     */
    @Query("""
            select e.fila, sum(e.libro.grosor), count(e) from Ejemplar e
            where e.bloque.id = :bloqueId and e.estado in :estados
            group by e.fila
            """)
    List<Object[]> ocupacionPorFila(@Param("bloqueId") Long bloqueId,
                                    @Param("estados") Collection<EstadoEjemplar> estados);

    /** Próximo valor de la secuencia para generar el código del ejemplar. */
    // nativeQuery = true: es SQL de PostgreSQL directo (no JPQL); nextval avanza la secuencia y devuelve el número.
    @Query(value = "select nextval('ejemplar_codigo_seq')", nativeQuery = true)
    long siguienteCodigo();
}
