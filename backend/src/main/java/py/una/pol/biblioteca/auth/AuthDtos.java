package py.una.pol.biblioteca.auth;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

/** DTOs (objetos JSON de entrada/salida) del login. */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** Cuerpo del POST /api/auth/login. Ambos campos obligatorios (@NotBlank). */
    public record LoginRequest(@NotBlank String nombreUsuario, @NotBlank String contrasena) {
    }

    /**
     * Respuesta del login.
     *
     * @param token    JWT que el frontend guarda y envía en "Authorization: Bearer ...".
     * @param expiraEn momento en que vence el token.
     * @param usuario  datos del usuario logueado.
     */
    public record LoginResponse(String token, Instant expiraEn, UsuarioSesion usuario) {
    }

    /** Datos del usuario logueado que necesita el frontend (para mostrar el nombre y decidir qué menús ver). */
    public record UsuarioSesion(Long id, String nombreUsuario, String nombre, String apellido, List<String> roles) {
    }
}
