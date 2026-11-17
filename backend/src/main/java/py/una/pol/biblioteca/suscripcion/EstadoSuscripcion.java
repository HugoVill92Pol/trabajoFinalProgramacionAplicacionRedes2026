package py.una.pol.biblioteca.suscripcion;

/** Estado guardado. "Vigente" o "vencida" no se guardan: se calculan con la fecha de vencimiento. */
public enum EstadoSuscripcion {
    /** En curso (puede estar vigente o vencida según la fecha de vencimiento). */
    ACTIVA,
    /** Cancelada manualmente; ya no permite préstamos. */
    CANCELADA
}
