package py.una.pol.biblioteca.ejemplar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {

    Optional<Ejemplar> findByCodigoIgnoreCase(String codigo);

    List<Ejemplar> findByLibroIdOrderByCodigoAsc(Long libroId);

    List<Ejemplar> findByEstadoOrderByFechaIngresoAscIdAsc(EstadoEjemplar estado);

    List<Ejemplar> findAllByOrderByCodigoAsc();

    boolean existsByLibroId(Long libroId);

    /** ¿El libro tiene ejemplares ubicados en algún bloque? */
    boolean existsByLibroIdAndBloqueIsNotNull(Long libroId);

    long countByLibroIdAndEstadoNot(Long libroId, EstadoEjemplar estado);

    long countByLibroIdAndEstado(Long libroId, EstadoEjemplar estado);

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
    @Query(value = "select nextval('ejemplar_codigo_seq')", nativeQuery = true)
    long siguienteCodigo();
}
