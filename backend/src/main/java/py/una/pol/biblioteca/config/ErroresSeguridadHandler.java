package py.una.pol.biblioteca.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Los errores 401 y 403 ocurren en los filtros de Spring Security, antes de llegar a los controladores,
 * por eso no los atrapa GlobalExceptionHandler. Esta clase escribe esas respuestas con el mismo formato JSON.
 *
 * Implementa dos interfaces de Spring Security:
 *  - AuthenticationEntryPoint: se invoca cuando la petición no está autenticada (401).
 *  - AccessDeniedHandler: se invoca cuando está autenticada pero sin permiso (403).
 */
@Component
public class ErroresSeguridadHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    /** 401: falta el token, es inválido o expiró. */
    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex)
            throws IOException {
        escribir(res, req, HttpStatus.UNAUTHORIZED, "Debe iniciar sesión (token ausente, inválido o expirado)");
    }

    /** 403: el token es válido pero el usuario no tiene el rol necesario. */
    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex)
            throws IOException {
        escribir(res, req, HttpStatus.FORBIDDEN, "No tiene permiso para acceder a este recurso");
    }

    /**
     * Escribe a mano la respuesta HTTP con el JSON de error (mismo formato que ApiError).
     *
     * @param res     respuesta HTTP donde se escribe.
     * @param req     petición, para obtener la ruta.
     * @param estado  401 o 403.
     * @param mensaje texto para el usuario.
     */
    private void escribir(HttpServletResponse res, HttpServletRequest req, HttpStatus estado, String mensaje)
            throws IOException {
        res.setStatus(estado.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        // Los mensajes son fijos y la ruta no contiene comillas, así que se puede armar el JSON directamente.
        String json = """
                {"timestamp":"%s","estado":%d,"error":"%s","mensaje":"%s","ruta":"%s","errores":[]}"""
                .formatted(LocalDateTime.now(), estado.value(), estado.getReasonPhrase(), mensaje,
                        req.getRequestURI().replace("\"", ""));
        res.getWriter().write(json);
    }
}
