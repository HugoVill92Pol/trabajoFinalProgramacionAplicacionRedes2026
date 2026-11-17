package py.una.pol.biblioteca.lector;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Acceso a la tabla lector (Spring Data JPA genera la implementación). */
public interface LectorRepository extends JpaRepository<Lector, Long> {

    /** ¿Ya hay un lector con ese documento? (al crear). */
    boolean existsByDocumento(String documento);

    /** ¿Hay OTRO lector con ese documento? (al editar). */
    boolean existsByDocumentoAndIdNot(String documento, Long id);

    /** Búsqueda por nombre, apellido, documento o número de socio (sin distinguir mayúsculas). */
    @Query("""
            select l from Lector l
            where lower(l.nombre) like lower(concat('%', :texto, '%'))
               or lower(l.apellido) like lower(concat('%', :texto, '%'))
               or l.documento like concat('%', :texto, '%')
               or lower(l.numeroSocio) like lower(concat('%', :texto, '%'))
            order by l.apellido, l.nombre
            """)
    List<Lector> buscar(@Param("texto") String texto);

    /** Todos los lectores ordenados por apellido y nombre. */
    List<Lector> findAllByOrderByApellidoAscNombreAsc();

    /** Próximo valor de la secuencia para generar el número de socio. */
    @Query(value = "select nextval('lector_numero_socio_seq')", nativeQuery = true)
    long siguienteNumeroSocio();
}
