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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuscripcionService {

    private final SuscripcionRepository suscripcionRepository;
    private final PagoRepository pagoRepository;
    private final LectorRepository lectorRepository;
    private final PlanService planService;

    public SuscripcionResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    public List<SuscripcionResponse> listarPorLector(Long lectorId) {
        return suscripcionRepository.findByLectorIdOrderByFechaInicioDescIdDesc(lectorId).stream()
                .map(this::aResponse).toList();
    }

    /** La suscripción del lector que le permite tomar préstamos hoy, si la tiene. */
    public Optional<Suscripcion> vigenteDe(Long lectorId) {
        LocalDate hoy = LocalDate.now();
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
        suscripcionRepository.save(s);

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
        LocalDate base = s.getFechaVencimiento().isBefore(hoy) ? hoy : s.getFechaVencimiento();
        s.setFechaVencimiento(base.plusMonths(req.meses()));
        return PagoResponse.de(guardarPago(s, req.meses(), req.medioPago(), hoy));
    }

    @Transactional
    public SuscripcionResponse cancelar(Long suscripcionId) {
        Suscripcion s = buscar(suscripcionId);
        if (s.getEstado() == EstadoSuscripcion.CANCELADA) {
            throw new ReglaNegocioException("La suscripción ya está cancelada");
        }
        s.setEstado(EstadoSuscripcion.CANCELADA);
        return aResponse(s);
    }

    private Pago guardarPago(Suscripcion s, int meses, MedioPago medio, LocalDate hoy) {
        Pago p = new Pago();
        p.setSuscripcion(s);
        p.setFechaPago(hoy);
        p.setMeses(meses);
        p.setMonto(s.getPlan().getPrecioMensual().multiply(BigDecimal.valueOf(meses)));
        p.setMedioPago(medio);
        return pagoRepository.save(p);
    }

    private Suscripcion buscar(Long id) {
        return suscripcionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Suscripción", id));
    }

    private SuscripcionResponse aResponse(Suscripcion s) {
        List<PagoResponse> pagos = pagoRepository.findBySuscripcionIdOrderByFechaPagoDescIdDesc(s.getId())
                .stream().map(PagoResponse::de).toList();
        Lector l = s.getLector();
        return new SuscripcionResponse(s.getId(), l.getId(), l.getNombre() + " " + l.getApellido(),
                s.getPlan().getId(), s.getPlan().getNombre(), s.getFechaInicio(), s.getFechaVencimiento(),
                s.getEstado(), s.estaVigente(LocalDate.now()), pagos);
    }
}
