package py.una.pol.biblioteca.prestamo;

import org.junit.jupiter.api.Test;
import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.ejemplar.Ejemplar;
import py.una.pol.biblioteca.ejemplar.EstadoEjemplar;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la multa y de las transiciones de estado del ejemplar al prestar y devolver.
 * Son tests unitarios puros (JUnit 5): no usan Spring ni base de datos.
 */
class PrestamoTest {

    /** Fecha de devolución prevista usada en todos los casos. */
    private static final LocalDate PREVISTA = LocalDate.of(2026, 11, 10);

    /** Arma un préstamo ACTIVO de 7 días con multa de 2000 por día y su ejemplar ya en estado PRESTADO. */
    private Prestamo prestamoActivo() {
        Ejemplar e = new Ejemplar();
        e.ubicar(new Bloque(), 1);
        e.prestar();
        Prestamo p = new Prestamo();
        p.setEjemplar(e);
        p.setFechaPrestamo(PREVISTA.minusDays(7));
        p.setFechaDevolucionPrevista(PREVISTA);
        p.setMultaPorDia(new BigDecimal("2000"));
        p.setEstado(EstadoPrestamo.ACTIVO);
        return p;
    }

    @Test
    void devolucionATiempoNoTieneMulta() {
        Prestamo p = prestamoActivo();
        p.registrarDevolucion(PREVISTA, false);
        assertEquals(0, p.getMulta().compareTo(BigDecimal.ZERO));
        assertEquals(EstadoPrestamo.DEVUELTO, p.getEstado());
        assertEquals(EstadoEjemplar.DISPONIBLE, p.getEjemplar().getEstado());
    }

    @Test
    void devolucionConTresDiasDeRetraso() {
        Prestamo p = prestamoActivo();
        p.registrarDevolucion(PREVISTA.plusDays(3), false);
        assertEquals(0, p.getMulta().compareTo(new BigDecimal("6000"))); // 3 días × 2000
    }

    @Test
    void devolucionDanadaDejaElEjemplarDanado() {
        Prestamo p = prestamoActivo();
        p.registrarDevolucion(PREVISTA, true);
        assertEquals(EstadoEjemplar.DANADO, p.getEjemplar().getEstado());
    }

    @Test
    void noSePuedeDevolverDosVeces() {
        Prestamo p = prestamoActivo();
        p.registrarDevolucion(PREVISTA, false);
        // assertThrows: el test pasa solo si la llamada lanza esa excepción.
        assertThrows(ReglaNegocioException.class, () -> p.registrarDevolucion(PREVISTA, false));
    }

    @Test
    void vencidoSeCalculaConLaFecha() {
        Prestamo p = prestamoActivo();
        assertFalse(p.estaVencido(PREVISTA)); // el mismo día de la fecha prevista todavía no está vencido
        assertTrue(p.estaVencido(PREVISTA.plusDays(1)));
    }

    @Test
    void noSePrestaUnEjemplarPendiente() {
        Ejemplar e = new Ejemplar(); // un ejemplar nuevo arranca en PENDIENTE_UBICACION
        assertThrows(ReglaNegocioException.class, e::prestar);
    }

    @Test
    void retirarLiberaElLugar() {
        Ejemplar e = new Ejemplar();
        e.ubicar(new Bloque(), 2);
        e.marcarDanado();
        e.retirar();
        assertEquals(EstadoEjemplar.RETIRADO, e.getEstado());
        assertEquals(null, e.getBloque());
        assertEquals(null, e.getFila());
    }

    @Test
    void noSeRetiraUnEjemplarDisponible() {
        Ejemplar e = new Ejemplar();
        e.ubicar(new Bloque(), 1);
        assertThrows(ReglaNegocioException.class, e::retirar);
    }
}
