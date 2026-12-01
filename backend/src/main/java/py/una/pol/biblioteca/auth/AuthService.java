package py.una.pol.biblioteca.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.auth.AuthDtos.LoginRequest;
import py.una.pol.biblioteca.auth.AuthDtos.LoginResponse;
import py.una.pol.biblioteca.auth.AuthDtos.UsuarioSesion;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.usuario.Rol;
import py.una.pol.biblioteca.usuario.Usuario;
import py.una.pol.biblioteca.usuario.UsuarioRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Login: verifica usuario y contraseña (BCrypt) y emite un token JWT firmado.
 * El token contiene el nombre de usuario (subject) y sus roles; vence a las N minutos.
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    /** Para buscar el usuario por nombre de usuario. */
    private final UsuarioRepository usuarioRepository;
    /** BCrypt: compara la contraseña escrita con el hash guardado. */
    private final PasswordEncoder passwordEncoder;
    /** Firma el token JWT (definido en JwtConfig). */
    private final JwtEncoder jwtEncoder;
    /** Cuántos minutos dura válido un token (app.jwt.duracion-minutos en application.yml). */
    private final long duracionMinutos;

    /** Constructor escrito a mano (no con Lombok) porque necesita @Value para leer la duración. */
    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                       @Value("${app.jwt.duracion-minutos}") long duracionMinutos) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.duracionMinutos = duracionMinutos;
    }

    /**
     * Valida las credenciales y, si son correctas, genera el token JWT.
     * Errores: BadCredentialsException -> 401 "Usuario o contraseña incorrectos";
     *          DisabledException -> 401 "El usuario está desactivado" (ver GlobalExceptionHandler).
     */
    public LoginResponse login(LoginRequest req) {
        // Mismo mensaje si no existe el usuario o si la contraseña es incorrecta: no revelar cuál falló.
        Usuario u = usuarioRepository.findByNombreUsuario(req.nombreUsuario())
                .orElseThrow(() -> new BadCredentialsException("credenciales"));
        if (!passwordEncoder.matches(req.contrasena(), u.getContrasena())) {
            throw new BadCredentialsException("credenciales");
        }
        if (!u.isActivo()) {
            throw new DisabledException("desactivado");
        }

        // ahora / expira: fecha de emisión y de vencimiento del token.
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(duracionMinutos, ChronoUnit.MINUTES);
        List<String> roles = roles(u);
        // claims: el "contenido" del token. Va firmado (no se puede alterar) pero NO cifrado (se puede leer).
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("biblioteca")             // quién emitió el token
                .subject(u.getNombreUsuario())    // a quién pertenece (se recupera con jwt.getSubject())
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim("roles", roles)            // roles; SecurityConfig los lee para autorizar
                .build();
        // header: indica el algoritmo de firma (HS256 = HMAC con SHA-256, clave simétrica).
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        // token: texto final "xxxxx.yyyyy.zzzzz" (header.claims.firma en Base64).
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginResponse(token, expira, sesion(u));
    }

    /** Datos del usuario dueño del token (GET /api/auth/yo). */
    public UsuarioSesion usuarioActual(String nombreUsuario) {
        Usuario u = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario inexistente"));
        return sesion(u);
    }

    /** Convierte la entidad Usuario en el DTO liviano que usa el frontend (sin contraseña ni email). */
    private UsuarioSesion sesion(Usuario u) {
        return new UsuarioSesion(u.getId(), u.getNombreUsuario(), u.getNombre(), u.getApellido(), roles(u));
    }

    /** Nombres de los roles del usuario, ordenados alfabéticamente (ej ["ADMINISTRADOR"]). */
    private List<String> roles(Usuario u) {
        return u.getRoles().stream().map(Rol::getNombre).sorted().toList();
    }
}
