package py.una.pol.biblioteca.common;

/**
 * Se lanza cuando se busca un recurso por id y no existe. Se responde con 404.
 * Extiende RuntimeException (excepción no chequeada): no hace falta declararla con "throws",
 * y además hace que Spring deshaga (rollback) la transacción en curso.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    /**
     * Arma el mensaje "Libro con id 5 no existe".
     *
     * @param recurso nombre del tipo de recurso (ej "Libro").
     * @param id      id que se buscó.
     */
    public RecursoNoEncontradoException(String recurso, Object id) {
        super(recurso + " con id " + id + " no existe");
    }

    /** Variante con un mensaje libre (cuando no se busca por id, ej. por código). */
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
