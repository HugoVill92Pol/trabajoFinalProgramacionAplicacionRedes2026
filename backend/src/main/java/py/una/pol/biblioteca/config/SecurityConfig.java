package py.una.pol.biblioteca.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static py.una.pol.biblioteca.usuario.Rol.ADMINISTRADOR;
import static py.una.pol.biblioteca.usuario.Rol.GESTOR_INVENTARIO;
import static py.una.pol.biblioteca.usuario.Rol.GESTOR_MEMBRESIAS;

/**
 * Seguridad de la API:
 * - Sin sesión en el servidor (stateless): cada petición trae su token JWT en "Authorization: Bearer ...".
 * - Reglas de acceso por rol según la tabla de permisos de la definición del proyecto.
 * - CORS habilitado solo para el origen del frontend.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final ErroresSeguridadHandler erroresSeguridad;

    @Value("${app.cors.origen-permitido}")
    private String origenPermitido;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // no hay cookies de sesión, el token viaja en una cabecera
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Públicos
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Usuarios y roles: solo administrador
                        .requestMatchers("/api/usuarios/**", "/api/roles/**").hasRole(ADMINISTRADOR)

                        // Inventario: consultar libros y ejemplares también lo puede hacer membresías
                        .requestMatchers(HttpMethod.GET, "/api/libros/**", "/api/ejemplares/**")
                        .hasAnyRole(ADMINISTRADOR, GESTOR_INVENTARIO, GESTOR_MEMBRESIAS)
                        .requestMatchers("/api/libros/**", "/api/bloques/**", "/api/ejemplares/**")
                        .hasAnyRole(ADMINISTRADOR, GESTOR_INVENTARIO)

                        // Membresías y préstamos
                        .requestMatchers("/api/lectores/**", "/api/planes/**", "/api/suscripciones/**",
                                "/api/prestamos/**")
                        .hasAnyRole(ADMINISTRADOR, GESTOR_MEMBRESIAS)

                        // Panel y datos de la sesión: cualquier usuario autenticado
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles()))
                        .authenticationEntryPoint(erroresSeguridad))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(erroresSeguridad)
                        .accessDeniedHandler(erroresSeguridad));
        return http.build();
    }

    /** Toma la lista "roles" del token y la convierte en autoridades ROLE_xxx para hasRole(...). */
    private JwtAuthenticationConverter convertidorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    /** CORS: solo el origen del frontend (nunca "*"). */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origenPermitido));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Location"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
