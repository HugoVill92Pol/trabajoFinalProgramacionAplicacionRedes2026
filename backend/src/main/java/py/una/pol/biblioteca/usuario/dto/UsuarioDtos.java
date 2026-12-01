package py.una.pol.biblioteca.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import py.una.pol.biblioteca.usuario.Rol;
import py.una.pol.biblioteca.usuario.Usuario;

import java.util.List;
import java.util.Set;

/** DTOs de entrada y salida del recurso /api/usuarios. */
public final class UsuarioDtos {

    /** Constructor privado: la clase solo agrupa records. */
    private UsuarioDtos() {
    }

    /**
     * Alta de usuario: la contraseña es obligatoria.
     *
     * @param nombreUsuario login, 3 a 50 caracteres.
     * @param contrasena    6 a 72 caracteres (72 es el máximo que procesa BCrypt).
     * @param email         debe tener formato de email válido (@Email).
     * @param roles         nombres de roles (ej "ADMINISTRADOR"); al menos uno.
     */
    public record UsuarioCrearRequest(
            @NotBlank @Size(min = 3, max = 50) String nombreUsuario,
            @NotBlank @Size(min = 6, max = 72) String contrasena,
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Email @Size(max = 120) String email,
            @NotEmpty(message = "debe tener al menos un rol") Set<String> roles) {
    }

    /**
     * Modificación: la contraseña es opcional (si viene vacía, no se cambia). El nombre de usuario no se cambia.
     *
     * @param activo false para desactivar al usuario (no podrá iniciar sesión).
     */
    public record UsuarioActualizarRequest(
            @Size(min = 6, max = 72) String contrasena,
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Email @Size(max = 120) String email,
            @NotNull Boolean activo,
            @NotEmpty(message = "debe tener al menos un rol") Set<String> roles) {
    }

    /** JSON que devuelve la API para un usuario (nunca incluye la contraseña). */
    public record UsuarioResponse(
            Long id,
            String nombreUsuario,
            String nombre,
            String apellido,
            String email,
            boolean activo,
            List<String> roles) {

        /** Fábrica: arma el DTO desde la entidad, con los nombres de roles ordenados. */
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombreUsuario(), u.getNombre(), u.getApellido(),
                    u.getEmail(), u.isActivo(),
                    u.getRoles().stream().map(Rol::getNombre).sorted().toList());
        }
    }

    /** JSON de un rol (para GET /api/roles). */
    public record RolResponse(Long id, String nombre, String descripcion) {

        /** Fábrica: arma el DTO desde la entidad. */
        public static RolResponse de(Rol r) {
            return new RolResponse(r.getId(), r.getNombre(), r.getDescripcion());
        }
    }
}
