package py.una.pol.biblioteca.auth;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(@NotBlank String nombreUsuario, @NotBlank String contrasena) {
    }

    public record LoginResponse(String token, Instant expiraEn, UsuarioSesion usuario) {
    }

    /** Datos del usuario logueado que necesita el frontend (para mostrar el nombre y decidir qué menús ver). */
    public record UsuarioSesion(Long id, String nombreUsuario, String nombre, String apellido, List<String> roles) {
    }
}
