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

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long duracionMinutos;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                       @Value("${app.jwt.duracion-minutos}") long duracionMinutos) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.duracionMinutos = duracionMinutos;
    }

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

        Instant ahora = Instant.now();
        Instant expira = ahora.plus(duracionMinutos, ChronoUnit.MINUTES);
        List<String> roles = roles(u);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("biblioteca")
                .subject(u.getNombreUsuario())
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim("roles", roles)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginResponse(token, expira, sesion(u));
    }

    /** Datos del usuario dueño del token (GET /api/auth/yo). */
    public UsuarioSesion usuarioActual(String nombreUsuario) {
        Usuario u = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario inexistente"));
        return sesion(u);
    }

    private UsuarioSesion sesion(Usuario u) {
        return new UsuarioSesion(u.getId(), u.getNombreUsuario(), u.getNombre(), u.getApellido(), roles(u));
    }

    private List<String> roles(Usuario u) {
        return u.getRoles().stream().map(Rol::getNombre).sorted().toList();
    }
}
