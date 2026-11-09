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

    private UsuarioDtos() {
    }

    /** Alta de usuario: la contraseña es obligatoria. */
    public record UsuarioCrearRequest(
            @NotBlank @Size(min = 3, max = 50) String nombreUsuario,
            @NotBlank @Size(min = 6, max = 72) String contrasena,
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Email @Size(max = 120) String email,
            @NotEmpty(message = "debe tener al menos un rol") Set<String> roles) {
    }

    /** Modificación: la contraseña es opcional (si viene vacía, no se cambia). El nombre de usuario no se cambia. */
    public record UsuarioActualizarRequest(
            @Size(min = 6, max = 72) String contrasena,
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Email @Size(max = 120) String email,
            @NotNull Boolean activo,
            @NotEmpty(message = "debe tener al menos un rol") Set<String> roles) {
    }

    public record UsuarioResponse(
            Long id,
            String nombreUsuario,
            String nombre,
            String apellido,
            String email,
            boolean activo,
            List<String> roles) {

        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombreUsuario(), u.getNombre(), u.getApellido(),
                    u.getEmail(), u.isActivo(),
                    u.getRoles().stream().map(Rol::getNombre).sorted().toList());
        }
    }

    public record RolResponse(Long id, String nombre, String descripcion) {

        public static RolResponse de(Rol r) {
            return new RolResponse(r.getId(), r.getNombre(), r.getDescripcion());
        }
    }
}
