package py.una.pol.biblioteca.ejemplar;

import org.junit.jupiter.api.Test;
import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.libro.Libro;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglasUbicacionTest {

    /** Bloque de 2 filas de 10 cm de largo, 30 cm de alto y 25 cm de profundidad. */
    private Bloque bloque() {
        Bloque b = new Bloque();
        b.setCantidadFilas(2);
        b.setAnchuraFila(new BigDecimal("10"));
        b.setAlturaFila(new BigDecimal("30"));
        b.setProfundidadFila(new BigDecimal("25"));
        return b;
    }

    private Libro libro(String altura, String profundidad, String grosor) {
        Libro l = new Libro();
        l.setAltura(new BigDecimal(altura));
        l.setProfundidad(new BigDecimal(profundidad));
        l.setGrosor(new BigDecimal(grosor));
        return l;
    }

    @Test
    void sinBloqueQuedaPendiente() {
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), null, Map.of());
        assertFalse(r.ubicado());
        assertEquals(MotivoSinUbicar.SIN_BLOQUE_PARA_CDD, r.motivo());
    }

    @Test
    void libroMasAltoQueLaFila() {
        var r = ReglasUbicacion.ubicar(libro("31", "15", "3"), bloque(), Map.of());
        assertEquals(MotivoSinUbicar.SUPERA_ALTURA, r.motivo());
    }

    @Test
    void libroMasProfundoQueLaFila() {
        var r = ReglasUbicacion.ubicar(libro("20", "26", "3"), bloque(), Map.of());
        assertEquals(MotivoSinUbicar.SUPERA_PROFUNDIDAD, r.motivo());
    }

    @Test
    void vaALaPrimeraFilaConEspacio() {
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), Map.of());
        assertTrue(r.ubicado());
        assertEquals(1, r.fila());
    }

    @Test
    void siLaFila1EstaLlenaVaALa2() {
        // Fila 1 con 8 cm ocupados: quedan 2 cm, no entra un libro de 3 cm
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), Map.of(1, new BigDecimal("8")));
        assertEquals(2, r.fila());
    }

    @Test
    void entraJustoCuandoElGrosorIgualaElEspacioLibre() {
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), Map.of(1, new BigDecimal("7")));
        assertEquals(1, r.fila());
    }

    @Test
    void todasLasFilasLlenas() {
        var ocupado = Map.of(1, new BigDecimal("9"), 2, new BigDecimal("9.5"));
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), ocupado);
        assertEquals(MotivoSinUbicar.SIN_ESPACIO, r.motivo());
    }
}
