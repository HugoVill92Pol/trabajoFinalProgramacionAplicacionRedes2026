package py.una.pol.biblioteca.prestamo;

/** Estado guardado. "Vencido" no se guarda: es un préstamo ACTIVO cuya fecha prevista ya pasó. */
public enum EstadoPrestamo {
    /** El lector todavía tiene el ejemplar. */
    ACTIVO,
    /** El ejemplar ya fue devuelto (estado final). */
    DEVUELTO
}
