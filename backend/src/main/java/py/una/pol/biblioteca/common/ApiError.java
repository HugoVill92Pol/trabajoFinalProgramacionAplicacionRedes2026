package py.una.pol.biblioteca.common;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato único de las respuestas de error de toda la API.
 * Ejemplo:
 * { "timestamp": "...", "estado": 400, "error": "Bad Request",
 *   "mensaje": "Datos inválidos", "ruta": "/api/libros",
 *   "errores": [ { "campo": "titulo", "mensaje": "no debe estar vacío" } ] }
 *
 * @param timestamp momento en que ocurrió el error.
 * @param estado    código HTTP numérico (400, 401, 403, 404, 409, 500...).
 * @param error     nombre estándar del código HTTP (ej "Not Found").
 * @param mensaje   explicación en castellano para mostrar al usuario.
 * @param ruta      URL que se pidió.
 * @param errores   lista de errores por campo (solo en validaciones; si no, vacía).
 */
public record ApiError(
        LocalDateTime timestamp,
        int estado,
        String error,
        String mensaje,
        String ruta,
        List<ErrorCampo> errores) {

    /**
     * Error de validación de un campo concreto del JSON recibido.
     *
     * @param campo   nombre del campo (ej "isbn").
     * @param mensaje qué está mal (ej "no debe estar vacío").
     */
    public record ErrorCampo(String campo, String mensaje) {
    }
}
