package py.una.pol.biblioteca.libro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    List<Libro> findAllByOrderByTituloAsc();

    /** Búsqueda por título, autor o ISBN. */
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
