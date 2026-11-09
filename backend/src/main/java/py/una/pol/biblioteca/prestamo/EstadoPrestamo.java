package py.una.pol.biblioteca.prestamo;

/** Estado guardado. "Vencido" no se guarda: es un préstamo ACTIVO cuya fecha prevista ya pasó. */
public enum EstadoPrestamo {
    ACTIVO,
    DEVUELTO
}
