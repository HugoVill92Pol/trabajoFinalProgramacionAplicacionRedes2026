package py.una.pol.biblioteca.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /** Cantidad de usuarios activos con el rol de administrador. */
    @Query("select count(u) from Usuario u join u.roles r where r.nombre = 'ADMINISTRADOR' and u.activo = true")
    long contarAdministradoresActivos();
}
