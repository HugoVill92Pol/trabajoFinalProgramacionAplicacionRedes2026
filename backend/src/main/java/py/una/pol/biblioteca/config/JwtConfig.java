package py.una.pol.biblioteca.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Configura cómo se firman (encoder) y se verifican (decoder) los tokens JWT.
 * Se usa una clave simétrica HMAC-SHA256: el mismo secreto firma y verifica.
 */
@Configuration
public class JwtConfig {

    /** Clave secreta (HMAC) con la que se firman y verifican los tokens. */
    private final SecretKey clave;

    /**
     * @param secreto texto secreto leído de application.yml (app.jwt.secreto). Debe tener 32+ caracteres
     *                (256 bits), que es lo mínimo que exige HS256; si no, la app no arranca.
     */
    public JwtConfig(@Value("${app.jwt.secreto}") String secreto) {
        if (secreto.length() < 32) {
            throw new IllegalStateException("app.jwt.secreto debe tener al menos 32 caracteres");
        }
        this.clave = new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /** Firma tokens nuevos. Lo usa AuthService al hacer login. */
    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave));
    }

    /**
     * Verifica la firma y la expiración de los tokens que llegan en cada petición.
     * Lo usa automáticamente Spring Security (oauth2ResourceServer en SecurityConfig).
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
