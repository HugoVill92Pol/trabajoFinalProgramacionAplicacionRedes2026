package py.una.pol.biblioteca.common;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato único de las respuestas de error de toda la API.
 * Ejemplo:
 * { "timestamp": "...", "estado": 400, "error": "Bad Request",
 *   "mensaje": "Datos inválidos", "ruta": "/api/libros",
 *   "errores": [ { "campo": "titulo", "mensaje": "no debe estar vacío" } ] }
 */
public record ApiError(
        LocalDateTime timestamp,
        int estado,
        String error,
        String mensaje,
        String ruta,
        List<ErrorCampo> errores) {

    public record ErrorCampo(String campo, String mensaje) {
    }
}
