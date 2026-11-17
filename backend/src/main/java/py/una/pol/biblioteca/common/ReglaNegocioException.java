package py.una.pol.biblioteca.common;

/**
 * Se lanza cuando la petición es válida en su formato pero viola una regla del negocio
 * (por ejemplo: prestar un ejemplar que no está disponible, o un ISBN repetido).
 * Se responde con 409 Conflict.
 * Como es RuntimeException, al lanzarse dentro de un @Transactional se deshacen los cambios.
 */
public class ReglaNegocioException extends RuntimeException {

    /** @param mensaje explicación que llega tal cual al usuario en el campo "mensaje" del ApiError. */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
