package py.una.pol.biblioteca.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Convierte las excepciones en respuestas JSON con el formato {@link ApiError}.
 * Así ningún controlador tiene que armar respuestas de error a mano.
 *
 *  - @RestControllerAdvice: Spring aplica esta clase a TODOS los controllers; cuando un método
 *    lanza una excepción, busca aquí el @ExceptionHandler cuyo tipo coincida y usa su respuesta.
 *  - @Slf4j: Lombok crea el campo "log" para escribir en el log de la aplicación.
 *  - Cada método recibe la excepción (ex) y la petición HTTP (req, de donde se saca la ruta).
 *
 * Nota: los 401/403 que detecta el filtro de seguridad (antes de llegar al controller)
 * no pasan por aquí, los maneja ErroresSeguridadHandler.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 400: falló Bean Validation sobre el DTO (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
        // errores: un elemento por cada campo que no pasó la validación (nombre del campo + mensaje).
        List<ApiError.ErrorCampo> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ApiError.ErrorCampo(e.getField(), e.getDefaultMessage()))
                .toList();
        return construir(HttpStatus.BAD_REQUEST, "Datos inválidos", req, errores);
    }

    /** 400: JSON mal formado o con tipos incorrectos. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", req, List.of());
    }

    /** 400: parámetro de la URL con tipo incorrecto (por ejemplo /api/libros/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> tipoParametro(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return construir(HttpStatus.BAD_REQUEST,
                "Valor inválido para el parámetro '" + ex.getName() + "'", req, List.of());
    }

    /** 401: usuario o contraseña incorrectos en el login. */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> credenciales(BadCredentialsException ex, HttpServletRequest req) {
        return construir(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos", req, List.of());
    }

    /** 401: el usuario existe pero está desactivado. */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiError> deshabilitado(DisabledException ex, HttpServletRequest req) {
        return construir(HttpStatus.UNAUTHORIZED, "El usuario está desactivado", req, List.of());
    }

    /** 403: autenticado pero sin el rol necesario (cuando lo detecta la capa de servicio). */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> accesoDenegado(AccessDeniedException ex, HttpServletRequest req) {
        return construir(HttpStatus.FORBIDDEN, "No tiene permiso para realizar esta operación", req, List.of());
    }

    /** 404: el recurso pedido no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest req) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), req, List.of());
    }

    /** 404: la ruta no existe. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> rutaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return construir(HttpStatus.NOT_FOUND, "La ruta no existe", req, List.of());
    }

    /** 405: método HTTP no soportado en esa ruta. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> metodo(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED, "Método " + ex.getMethod() + " no permitido", req, List.of());
    }

    /** 409: se violó una regla del negocio. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiError> reglaNegocio(ReglaNegocioException ex, HttpServletRequest req) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), req, List.of());
    }

    /** 409: la base de datos rechazó la operación (por ejemplo, un valor único repetido). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violación de integridad: {}", ex.getMostSpecificCause().getMessage());
        return construir(HttpStatus.CONFLICT,
                "La operación viola una restricción de la base de datos (dato duplicado o en uso)", req, List.of());
    }

    /** 500: cualquier error no previsto. Se registra en el log y no se exponen detalles internos. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inesperado(Exception ex, HttpServletRequest req) {
        log.error("Error no controlado en {}", req.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", req, List.of());
    }

    /**
     * Arma la respuesta HTTP con el cuerpo {@link ApiError}.
     *
     * @param estado  código HTTP a devolver (400, 404, 409...).
     * @param mensaje texto legible que el frontend muestra al usuario.
     * @param req     petición original, para incluir la ruta que falló.
     * @param errores detalle por campo (vacío salvo en errores de validación).
     */
    private ResponseEntity<ApiError> construir(HttpStatus estado, String mensaje, HttpServletRequest req,
                                               List<ApiError.ErrorCampo> errores) {
        ApiError cuerpo = new ApiError(LocalDateTime.now(), estado.value(), estado.getReasonPhrase(),
                mensaje, req.getRequestURI(), errores);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
