package py.una.pol.biblioteca.ejemplar;

import org.junit.jupiter.api.Test;
import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.libro.Libro;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitarios (JUnit 5) de la regla de ubicación. No levantan Spring ni usan base de datos:
 * se arman objetos en memoria y se verifica el resultado con assertEquals / assertTrue / assertFalse.
 * Cada método @Test es un caso independiente; el nombre describe la situación que prueba.
 */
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

    /** Crea un libro con las medidas indicadas (en cm; como texto para construir BigDecimal exactos). */
    private Libro libro(String altura, String profundidad, String grosor) {
        Libro l = new Libro();
        l.setAltura(new BigDecimal(altura));
        l.setProfundidad(new BigDecimal(profundidad));
        l.setGrosor(new BigDecimal(grosor));
        return l;
    }

    @Test
    void sinBloqueQuedaPendiente() { // bloque null = ningún bloque cubre la CDD
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), null, Map.of());
        assertFalse(r.ubicado());
        assertEquals(MotivoSinUbicar.SIN_BLOQUE_PARA_CDD, r.motivo());
    }

    @Test
    void libroMasAltoQueLaFila() { // 31 cm > 30 cm de alto de fila
        var r = ReglasUbicacion.ubicar(libro("31", "15", "3"), bloque(), Map.of());
        assertEquals(MotivoSinUbicar.SUPERA_ALTURA, r.motivo());
    }

    @Test
    void libroMasProfundoQueLaFila() { // 26 cm > 25 cm de profundidad
        var r = ReglasUbicacion.ubicar(libro("20", "26", "3"), bloque(), Map.of());
        assertEquals(MotivoSinUbicar.SUPERA_PROFUNDIDAD, r.motivo());
    }

    @Test
    void vaALaPrimeraFilaConEspacio() { // bloque vacío -> fila 1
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
    void entraJustoCuandoElGrosorIgualaElEspacioLibre() { // 10 - 7 = 3 cm libres, el libro mide 3: entra (<=)
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), Map.of(1, new BigDecimal("7")));
        assertEquals(1, r.fila());
    }

    @Test
    void todasLasFilasLlenas() { // quedan 1 y 0.5 cm libres, el libro necesita 3
        var ocupado = Map.of(1, new BigDecimal("9"), 2, new BigDecimal("9.5"));
        var r = ReglasUbicacion.ubicar(libro("20", "15", "3"), bloque(), ocupado);
        assertEquals(MotivoSinUbicar.SIN_ESPACIO, r.motivo());
    }
}
