package py.una.pol.biblioteca.common;

/**
 * Se lanza cuando la petición es válida en su formato pero viola una regla del negocio
 * (por ejemplo: prestar un ejemplar que no está disponible, o un ISBN repetido).
 * Se responde con 409 Conflict.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
