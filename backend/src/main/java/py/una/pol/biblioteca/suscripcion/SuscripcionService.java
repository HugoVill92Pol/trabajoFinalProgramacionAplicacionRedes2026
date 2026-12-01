package py.una.pol.biblioteca.suscripcion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.lector.Lector;
import py.una.pol.biblioteca.lector.LectorRepository;
import py.una.pol.biblioteca.plan.Plan;
import py.una.pol.biblioteca.plan.PlanService;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.PagoRequest;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.PagoResponse;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.SuscripcionCrearRequest;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.SuscripcionResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de negocio de suscripciones y pagos: alta (con primer pago), renovación por pago,
 * cancelación y consulta de la suscripción vigente de un lector.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuscripcionService {

    /** Acceso a la tabla suscripcion. */
    private final SuscripcionRepository suscripcionRepository;
    /** Acceso a la tabla pago. */
    private final PagoRepository pagoRepository;
    /** Para buscar el lector que se suscribe. */
    private final LectorRepository lectorRepository;
    /** Para buscar el plan elegido. */
    private final PlanService planService;

    /** Una suscripción por id, con sus pagos. */
    public SuscripcionResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /** Historial de suscripciones de un lector. */
    public List<SuscripcionResponse> listarPorLector(Long lectorId) {
        return suscripcionRepository.findByLectorIdOrderByFechaInicioDescIdDesc(lectorId).stream()
                .map(this::aResponse).toList();
    }

    /** La suscripción del lector que le permite tomar préstamos hoy, si la tiene. */
    public Optional<Suscripcion> vigenteDe(Long lectorId) {
        LocalDate hoy = LocalDate.now();
        // Busca la ACTIVA y la descarta (Optional vacío) si ya venció.
        return suscripcionRepository.findByLectorIdAndEstado(lectorId, EstadoSuscripcion.ACTIVA)
                .filter(s -> s.estaVigente(hoy));
    }

    /**
     * Crea la suscripción junto con su primer pago.
     * Inicio = hoy; vencimiento = hoy + meses pagados.
     */
    @Transactional
    public SuscripcionResponse crear(SuscripcionCrearRequest req) {
        Lector lector = lectorRepository.findById(req.lectorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Lector", req.lectorId()));
        if (!lector.isActivo()) {
            throw new ReglaNegocioException("El lector está inactivo y no puede suscribirse");
        }
        Plan plan = planService.buscar(req.planId());
        if (!plan.isActivo()) {
            throw new ReglaNegocioException("El plan '" + plan.getNombre() + "' está inactivo");
        }
        if (suscripcionRepository.findByLectorIdAndEstado(lector.getId(), EstadoSuscripcion.ACTIVA).isPresent()) {
            throw new ReglaNegocioException(
                    "El lector ya tiene una suscripción activa. Renuévela con un pago o cancélela para cambiar de plan");
        }

        LocalDate hoy = LocalDate.now();
        Suscripcion s = new Suscripcion();
        s.setLector(lector);
        s.setPlan(plan);
        s.setFechaInicio(hoy);
        s.setFechaVencimiento(hoy.plusMonths(req.meses()));
        s.setEstado(EstadoSuscripcion.ACTIVA);
        suscripcionRepository.save(s); // primero se guarda para que tenga id antes de asociarle el pago

        guardarPago(s, req.meses(), req.medioPago(), hoy);
        return aResponse(s);
    }

    /**
     * Registra un pago y extiende el vencimiento. Se cuenta desde el vencimiento actual si todavía no pasó,
     * o desde hoy si ya pasó (el lector no paga los días en que no estuvo suscripto).
     */
    @Transactional
    public PagoResponse registrarPago(Long suscripcionId, PagoRequest req) {
        Suscripcion s = buscar(suscripcionId);
        if (s.getEstado() == EstadoSuscripcion.CANCELADA) {
            throw new ReglaNegocioException("La suscripción está cancelada y no admite pagos");
        }
        LocalDate hoy = LocalDate.now();
        // base: desde dónde se suman los meses nuevos.
        LocalDate base = s.getFechaVencimiento().isBefore(hoy) ? hoy : s.getFechaVencimiento();
        s.setFechaVencimiento(base.plusMonths(req.meses()));
        return PagoResponse.de(guardarPago(s, req.meses(), req.medioPago(), hoy));
    }

    /** Cancela una suscripción (deja de estar vigente). 409 si ya estaba cancelada. */
    @Transactional
    public SuscripcionResponse cancelar(Long suscripcionId) {
        Suscripcion s = buscar(suscripcionId);
        if (s.getEstado() == EstadoSuscripcion.CANCELADA) {
            throw new ReglaNegocioException("La suscripción ya está cancelada");
        }
        s.setEstado(EstadoSuscripcion.CANCELADA);
        return aResponse(s);
    }

    /**
     * Crea y guarda un pago. El monto lo calcula el sistema: precio mensual del plan × meses.
     *
     * @param s     suscripción a la que se imputa.
     * @param meses meses pagados.
     * @param medio forma de pago.
     * @param hoy   fecha del pago.
     */
    private Pago guardarPago(Suscripcion s, int meses, MedioPago medio, LocalDate hoy) {
        Pago p = new Pago();
        p.setSuscripcion(s);
        p.setFechaPago(hoy);
        p.setMeses(meses);
        p.setMonto(s.getPlan().getPrecioMensual().multiply(BigDecimal.valueOf(meses)));
        p.setMedioPago(medio);
        return pagoRepository.save(p);
    }

    /** Busca la entidad o lanza 404. */
    private Suscripcion buscar(Long id) {
        return suscripcionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Suscripción", id));
    }

    /** Arma el DTO con los pagos y el indicador "vigente" calculado a hoy. */
    private SuscripcionResponse aResponse(Suscripcion s) {
        List<PagoResponse> pagos = pagoRepository.findBySuscripcionIdOrderByFechaPagoDescIdDesc(s.getId())
                .stream().map(PagoResponse::de).toList();
        Lector l = s.getLector();
        return new SuscripcionResponse(s.getId(), l.getId(), l.getNombre() + " " + l.getApellido(),
                s.getPlan().getId(), s.getPlan().getNombre(), s.getFechaInicio(), s.getFechaVencimiento(),
                s.getEstado(), s.estaVigente(LocalDate.now()), pagos);
    }
}
