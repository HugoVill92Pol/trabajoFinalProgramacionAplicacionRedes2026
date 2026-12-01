package py.una.pol.biblioteca.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/** Acceso a la tabla rol (Spring Data genera la implementación). */
public interface RolRepository extends JpaRepository<Rol, Long> {

    /** Busca los roles cuyos nombres estén en la colección (WHERE nombre IN (...)). */
    List<Rol> findByNombreIn(Collection<String> nombres);
}
