package py.una.pol.biblioteca.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import py.una.pol.biblioteca.auth.AuthDtos.LoginRequest;
import py.una.pol.biblioteca.auth.AuthDtos.LoginResponse;
import py.una.pol.biblioteca.auth.AuthDtos.UsuarioSesion;

/** Endpoints de autenticación (/api/auth). El login es público; /yo requiere token. */
@Tag(name = "Autenticación")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /** Lógica de login y emisión de tokens. */
    private final AuthService authService;

    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT para enviar en la cabecera Authorization: Bearer <token>")
    // POST /api/auth/login — cuerpo {nombreUsuario, contrasena}; responde {token, expiraEn, usuario}.
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @Operation(summary = "Datos del usuario de la sesión actual")
    // GET /api/auth/yo — @AuthenticationPrincipal inyecta el JWT ya validado de la petición;
    // su "subject" es el nombre de usuario.
    @GetMapping("/yo")
    public UsuarioSesion yo(@AuthenticationPrincipal Jwt jwt) {
        return authService.usuarioActual(jwt.getSubject());
    }
}
