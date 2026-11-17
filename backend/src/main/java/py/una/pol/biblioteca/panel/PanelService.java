package py.una.pol.biblioteca.panel;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.ejemplar.EjemplarRepository;
import py.una.pol.biblioteca.ejemplar.EstadoEjemplar;
import py.una.pol.biblioteca.libro.LibroDtos.LibroResponse;
import py.una.pol.biblioteca.libro.LibroService;
import py.una.pol.biblioteca.prestamo.EstadoPrestamo;
import py.una.pol.biblioteca.prestamo.PrestamoRepository;
import py.una.pol.biblioteca.suscripcion.SuscripcionRepository;

import java.time.LocalDate;
import java.util.List;

/** Resumen para la pantalla de inicio. El frontend muestra a cada usuario las tarjetas de su rol. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PanelService {

    /** Para contar préstamos activos y vencidos. */
    private final PrestamoRepository prestamoRepository;
    /** Para contar suscripciones vigentes. */
    private final SuscripcionRepository suscripcionRepository;
    /** Para contar ejemplares pendientes de ubicación. */
    private final EjemplarRepository ejemplarRepository;
    /** Para obtener los libros bajo stock mínimo (ya con stock calculado). */
    private final LibroService libroService;

    /**
     * JSON del panel.
     *
     * @param prestamosActivos      préstamos sin devolver (incluye vencidos).
     * @param prestamosVencidos     préstamos sin devolver con la fecha prevista pasada.
     * @param suscripcionesVigentes suscripciones activas y no vencidas.
     * @param ejemplaresPendientes  ejemplares que no se pudieron ubicar en un bloque.
     * @param librosBajoStockMinimo libros con menos copias que su stock mínimo.
     */
    public record PanelResponse(
            long prestamosActivos,
            long prestamosVencidos,
            long suscripcionesVigentes,
            long ejemplaresPendientes,
            List<LibroResponse> librosBajoStockMinimo) {
    }

    /** Calcula todos los contadores a la fecha de hoy. */
    public PanelResponse resumen() {
        LocalDate hoy = LocalDate.now();
        return new PanelResponse(
                prestamoRepository.countByEstado(EstadoPrestamo.ACTIVO),
                prestamoRepository.countByEstadoAndFechaDevolucionPrevistaBefore(EstadoPrestamo.ACTIVO, hoy),
                suscripcionRepository.contarVigentes(hoy),
                ejemplarRepository.countByEstado(EstadoEjemplar.PENDIENTE_UBICACION),
                libroService.bajoStockMinimo());
    }
}
