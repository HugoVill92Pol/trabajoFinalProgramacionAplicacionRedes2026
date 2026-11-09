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

    private final PrestamoRepository prestamoRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final EjemplarRepository ejemplarRepository;
    private final LibroService libroService;

    public record PanelResponse(
            long prestamosActivos,
            long prestamosVencidos,
            long suscripcionesVigentes,
            long ejemplaresPendientes,
            List<LibroResponse> librosBajoStockMinimo) {
    }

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
