package py.una.pol.biblioteca.libro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Acceso a datos de la tabla libro. Es una interfaz: Spring Data JPA genera la implementación.
 * Al extender JpaRepository<Libro, Long> ya se tienen findById, findAll, save, delete, etc.
 * Los métodos con nombres como "existsByIsbn" se traducen solos a SQL a partir del nombre.
 */
public interface LibroRepository extends JpaRepository<Libro, Long> {

    /** ¿Existe algún libro con este ISBN? (para evitar duplicados al crear). */
    boolean existsByIsbn(String isbn);

    /** ¿Existe OTRO libro (id distinto) con este ISBN? (para evitar duplicados al editar). */
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    /** Todos los libros ordenados alfabéticamente por título. */
    List<Libro> findAllByOrderByTituloAsc();

    /**
     * Búsqueda por título, autor o ISBN.
     * Consulta JPQL (sobre las clases Java, no sobre las tablas). "like %texto%" = contiene;
     * lower() hace que no distinga mayúsculas. :texto se reemplaza por el parámetro @Param("texto").
     */
    @Query("""
            select l from Libro l
            where lower(l.titulo) like lower(concat('%', :texto, '%'))
               or lower(l.autor) like lower(concat('%', :texto, '%'))
               or l.isbn like concat('%', :texto, '%')
            order by l.titulo
            """)
    List<Libro> buscar(@Param("texto") String texto);

    /** Libros cuyo stock total (ejemplares no retirados) es menor que su stock mínimo. */
    @Query("""
            select l from Libro l
            where l.stockMinimo > (select count(e) from Ejemplar e
                                   where e.libro = l and e.estado <> py.una.pol.biblioteca.ejemplar.EstadoEjemplar.RETIRADO)
            order by l.titulo
            """)
    List<Libro> bajoStockMinimo();
}
