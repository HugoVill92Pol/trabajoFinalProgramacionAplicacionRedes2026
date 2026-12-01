package py.una.pol.biblioteca.suscripcion;

/** Formas de pago aceptadas para una suscripción (se guarda como texto en la tabla pago). */
public enum MedioPago {
    /** Pago en efectivo. */
    EFECTIVO,
    /** Pago con tarjeta. */
    TARJETA,
    /** Transferencia bancaria. */
    TRANSFERENCIA
}
