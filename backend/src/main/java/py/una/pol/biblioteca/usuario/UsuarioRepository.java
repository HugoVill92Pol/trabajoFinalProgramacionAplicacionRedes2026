package py.una.pol.biblioteca.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/** Acceso a la tabla usuario. Los nombres de método se traducen solos a consultas SQL. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Busca por nombre de usuario; Optional vacío si no existe (lo usa el login). */
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    /** ¿Ya hay un usuario con ese nombre? */
    boolean existsByNombreUsuario(String nombreUsuario);

    /** ¿Ya hay un usuario con ese email? (sin distinguir mayúsculas). */
    boolean existsByEmailIgnoreCase(String email);

    /** ¿Hay OTRO usuario (id distinto) con ese email? (para validar al editar). */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /** Cantidad de usuarios activos con el rol de administrador. */
    @Query("select count(u) from Usuario u join u.roles r where r.nombre = 'ADMINISTRADOR' and u.activo = true")
    long contarAdministradoresActivos();
}
