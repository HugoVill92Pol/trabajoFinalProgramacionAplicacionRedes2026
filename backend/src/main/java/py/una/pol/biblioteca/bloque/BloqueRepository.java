package py.una.pol.biblioteca.bloque;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla bloque (Spring Data JPA genera la implementación). */
public interface BloqueRepository extends JpaRepository<Bloque, Long> {

    /** ¿Ya existe un bloque con ese código? (sin distinguir mayúsculas). */
    boolean existsByCodigoIgnoreCase(String codigo);

    /** ¿Existe OTRO bloque con ese código? (para validar al editar). */
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    /** Todos los bloques ordenados por el inicio de su rango CDD. */
    List<Bloque> findAllByOrderByCddInicioAsc();

    /** Bloque activo cuyo rango contiene la clasificación (como los rangos no se superponen, hay uno o ninguno). */
    @Query("select b from Bloque b where b.activo = true and :cdd between b.cddInicio and b.cddFin")
    Optional<Bloque> findActivoParaCdd(@Param("cdd") BigDecimal cdd);

    /**
     * ¿Hay otro bloque activo cuyo rango se superpone con [inicio, fin]?
     * Dos rangos se superponen si cada uno empieza antes de que termine el otro.
     * {@code idExcluido} permite ignorar al propio bloque cuando se modifica (usar -1 al crear).
     */
    @Query("""
            select count(b) > 0 from Bloque b
            where b.activo = true and b.id <> :idExcluido
              and b.cddInicio <= :fin and b.cddFin >= :inicio
            """)
    boolean existeSuperposicion(@Param("inicio") BigDecimal inicio, @Param("fin") BigDecimal fin,
                                @Param("idExcluido") Long idExcluido);
}
