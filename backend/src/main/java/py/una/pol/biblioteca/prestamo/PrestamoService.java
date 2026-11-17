package py.una.pol.biblioteca.prestamo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.ejemplar.Ejemplar;
import py.una.pol.biblioteca.ejemplar.EjemplarService;
import py.una.pol.biblioteca.ejemplar.EstadoEjemplar;
import py.una.pol.biblioteca.lector.Lector;
import py.una.pol.biblioteca.lector.LectorRepository;
import py.una.pol.biblioteca.plan.Plan;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.DevolucionRequest;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.FiltroPrestamo;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.PrestamoRequest;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.PrestamoResponse;
import py.una.pol.biblioteca.suscripcion.Suscripcion;
import py.una.pol.biblioteca.suscripcion.SuscripcionService;

import java.time.LocalDate;
import java.util.List;

/** Lógica de negocio de los préstamos: listado con filtros, registro (con todas sus validaciones) y devolución. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrestamoService {

    /** Acceso a la tabla prestamo. */
    private final PrestamoRepository prestamoRepository;
    /** Para buscar el lector del préstamo. */
    private final LectorRepository lectorRepository;
    /** Para obtener la suscripción vigente del lector (y de ahí su plan). */
    private final SuscripcionService suscripcionService;
    /** Para buscar el ejemplar por código. */
    private final EjemplarService ejemplarService;

    /** Lista préstamos según el filtro (null = todos). */
    public List<PrestamoResponse> listar(FiltroPrestamo filtro) {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> prestamos;
        if (filtro == null) {
            prestamos = prestamoRepository.findAllByOrderByFechaPrestamoDescIdDesc();
        } else {
            // switch con "->" (Java 14+): devuelve un valor según el filtro.
            // VENCIDO = ACTIVO con fecha prevista anterior a hoy.
            prestamos = switch (filtro) {
                case ACTIVO -> prestamoRepository.findByEstadoOrderByFechaPrestamoDescIdDesc(EstadoPrestamo.ACTIVO);
                case DEVUELTO -> prestamoRepository.findByEstadoOrderByFechaPrestamoDescIdDesc(EstadoPrestamo.DEVUELTO);
                case VENCIDO -> prestamoRepository
                        .findByEstadoAndFechaDevolucionPrevistaBeforeOrderByFechaDevolucionPrevistaAsc(
                                EstadoPrestamo.ACTIVO, hoy);
            };
        }
        return prestamos.stream().map(p -> PrestamoResponse.de(p, hoy)).toList();
    }

    /** Historial de préstamos de un lector. */
    public List<PrestamoResponse> listarPorLector(Long lectorId) {
        LocalDate hoy = LocalDate.now();
        return prestamoRepository.findByLectorIdOrderByFechaPrestamoDescIdDesc(lectorId).stream()
                .map(p -> PrestamoResponse.de(p, hoy)).toList();
    }

    /** Un préstamo por id (404 si no existe). */
    public PrestamoResponse obtener(Long id) {
        return PrestamoResponse.de(buscar(id), LocalDate.now());
    }

    /**
     * Registra un préstamo. Condiciones (definición, sección 10):
     * 1. lector activo con suscripción vigente;
     * 2. préstamos activos < máximo de libros del plan;
     * 3. sin préstamos vencidos sin devolver;
     * 4. ejemplar DISPONIBLE.
     */
    @Transactional
    public PrestamoResponse registrar(PrestamoRequest req) {
        LocalDate hoy = LocalDate.now();
        Lector lector = lectorRepository.findById(req.lectorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Lector", req.lectorId()));
        if (!lector.isActivo()) {
            throw new ReglaNegocioException("El lector está inactivo");
        }

        Suscripcion suscripcion = suscripcionService.vigenteDe(lector.getId())
                .orElseThrow(() -> new ReglaNegocioException("El lector no tiene una suscripción vigente"));
        Plan plan = suscripcion.getPlan(); // las condiciones del préstamo salen del plan del lector

        // activos: préstamos que el lector todavía no devolvió.
        long activos = prestamoRepository.countByLectorIdAndEstado(lector.getId(), EstadoPrestamo.ACTIVO);
        if (activos >= plan.getMaxLibros()) {
            throw new ReglaNegocioException("El lector alcanzó el máximo de " + plan.getMaxLibros()
                    + " libros en préstamo de su plan " + plan.getNombre());
        }

        if (prestamoRepository.existsByLectorIdAndEstadoAndFechaDevolucionPrevistaBefore(
                lector.getId(), EstadoPrestamo.ACTIVO, hoy)) {
            throw new ReglaNegocioException("El lector tiene préstamos vencidos sin devolver");
        }

        Ejemplar ejemplar = ejemplarService.buscarPorCodigo(req.ejemplarCodigo());
        if (ejemplar.getEstado() != EstadoEjemplar.DISPONIBLE) {
            throw new ReglaNegocioException("El ejemplar " + ejemplar.getCodigo() + " no está disponible (estado: "
                    + ejemplar.getEstado() + ")");
        }
        ejemplar.prestar(); // DISPONIBLE -> PRESTADO (se guarda al terminar la transacción)

        Prestamo p = new Prestamo();
        p.setLector(lector);
        p.setEjemplar(ejemplar);
        p.setFechaPrestamo(hoy);
        p.setFechaDevolucionPrevista(hoy.plusDays(plan.getDiasPrestamo()));
        p.setMultaPorDia(plan.getMultaPorDia()); // se copia: si el plan cambia después, este préstamo no se altera
        p.setEstado(EstadoPrestamo.ACTIVO);
        return PrestamoResponse.de(prestamoRepository.save(p), hoy);
    }

    /** Registra la devolución (hoy), calcula la multa y libera o marca dañado el ejemplar. */
    @Transactional
    public PrestamoResponse devolver(Long id, DevolucionRequest req) {
        LocalDate hoy = LocalDate.now();
        Prestamo p = buscar(id);
        p.registrarDevolucion(hoy, req.volvioDanado());
        return PrestamoResponse.de(p, hoy);
    }

    /** Busca la entidad o lanza 404. */
    private Prestamo buscar(Long id) {
        return prestamoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", id));
    }
}
