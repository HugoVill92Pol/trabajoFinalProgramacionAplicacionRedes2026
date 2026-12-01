package py.una.pol.biblioteca.plan;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.plan.PlanDtos.PlanRequest;
import py.una.pol.biblioteca.plan.PlanDtos.PlanResponse;
import py.una.pol.biblioteca.suscripcion.SuscripcionRepository;

import java.util.List;

/** Lógica de negocio de los planes de membresía (nombre único; no se borra un plan que ya se usó). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanService {

    /** Acceso a la tabla plan. */
    private final PlanRepository planRepository;
    /** Para saber si el plan fue usado en alguna suscripción (impide eliminarlo). */
    private final SuscripcionRepository suscripcionRepository;

    /** Lista planes; si soloActivos es true, solo los que se pueden contratar. */
    public List<PlanResponse> listar(boolean soloActivos) {
        List<Plan> planes = soloActivos
                ? planRepository.findByActivoTrueOrderByNombreAsc()
                : planRepository.findAllByOrderByNombreAsc();
        return planes.stream().map(PlanResponse::de).toList();
    }

    /** Un plan por id, como DTO. */
    public PlanResponse obtener(Long id) {
        return PlanResponse.de(buscar(id));
    }

    /** Devuelve la entidad o lanza 404. Público porque lo usa SuscripcionService. */
    public Plan buscar(Long id) {
        return planRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Plan", id));
    }

    /** Crea un plan activo. 409 si el nombre ya existe. */
    @Transactional
    public PlanResponse crear(PlanRequest req) {
        if (planRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new ReglaNegocioException("Ya existe un plan con el nombre '" + req.nombre() + "'");
        }
        Plan p = new Plan();
        copiar(req, p);
        p.setActivo(true);
        return PlanResponse.de(planRepository.save(p));
    }

    /** Modificar un plan no altera los préstamos ya registrados: cada préstamo guarda su fecha prevista y su multa. */
    @Transactional
    public PlanResponse actualizar(Long id, PlanRequest req) {
        Plan p = buscar(id);
        if (planRepository.existsByNombreIgnoreCaseAndIdNot(req.nombre(), id)) {
            throw new ReglaNegocioException("Ya existe otro plan con el nombre '" + req.nombre() + "'");
        }
        copiar(req, p);
        if (req.activo() != null) {
            p.setActivo(req.activo());
        }
        return PlanResponse.de(p);
    }

    /** Solo se elimina si ninguna suscripción lo usó; si no, hay que desactivarlo. */
    @Transactional
    public void eliminar(Long id) {
        Plan p = buscar(id);
        if (suscripcionRepository.existsByPlanId(id)) {
            throw new ReglaNegocioException("El plan tiene suscripciones registradas; desactívelo en lugar de eliminarlo");
        }
        planRepository.delete(p);
    }

    /** Copia los datos del request a la entidad. */
    private void copiar(PlanRequest req, Plan p) {
        p.setNombre(req.nombre().trim());
        p.setPrecioMensual(req.precioMensual());
        p.setMaxLibros(req.maxLibros());
        p.setDiasPrestamo(req.diasPrestamo());
        p.setMultaPorDia(req.multaPorDia());
    }
}
