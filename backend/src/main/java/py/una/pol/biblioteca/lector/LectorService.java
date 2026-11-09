package py.una.pol.biblioteca.lector;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.lector.LectorDtos.LectorRequest;
import py.una.pol.biblioteca.lector.LectorDtos.LectorResponse;
import py.una.pol.biblioteca.prestamo.EstadoPrestamo;
import py.una.pol.biblioteca.prestamo.PrestamoRepository;
import py.una.pol.biblioteca.suscripcion.SuscripcionRepository;
import py.una.pol.biblioteca.suscripcion.SuscripcionService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LectorService {

    private final LectorRepository lectorRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final SuscripcionService suscripcionService;
    private final PrestamoRepository prestamoRepository;

    /** Lista todos los lectores, o los que coinciden con el texto (nombre, apellido, documento o n.º de socio). */
    public List<LectorResponse> listar(String texto) {
        List<Lector> lectores = (texto == null || texto.isBlank())
                ? lectorRepository.findAllByOrderByApellidoAscNombreAsc()
                : lectorRepository.buscar(texto.trim());
        return lectores.stream().map(this::aResponse).toList();
    }

    public LectorResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    @Transactional
    public LectorResponse crear(LectorRequest req) {
        if (lectorRepository.existsByDocumento(req.documento())) {
            throw new ReglaNegocioException("Ya existe un lector con el documento " + req.documento());
        }
        Lector l = new Lector();
        copiar(req, l);
        l.setNumeroSocio("S-" + lectorRepository.siguienteNumeroSocio());
        l.setFechaAlta(LocalDate.now());
        l.setActivo(true);
        return aResponse(lectorRepository.save(l));
    }

    @Transactional
    public LectorResponse actualizar(Long id, LectorRequest req) {
        Lector l = buscar(id);
        if (lectorRepository.existsByDocumentoAndIdNot(req.documento(), id)) {
            throw new ReglaNegocioException("Ya existe otro lector con el documento " + req.documento());
        }
        copiar(req, l);
        if (req.activo() != null) {
            l.setActivo(req.activo());
        }
        return aResponse(l);
    }

    /** Solo se elimina si no tiene historial; si lo tiene, hay que desactivarlo. */
    @Transactional
    public void eliminar(Long id) {
        Lector l = buscar(id);
        if (suscripcionRepository.existsByLectorId(id) || prestamoRepository.existsByLectorId(id)) {
            throw new ReglaNegocioException(
                    "El lector tiene suscripciones o préstamos registrados; desactívelo en lugar de eliminarlo");
        }
        lectorRepository.delete(l);
    }

    private Lector buscar(Long id) {
        return lectorRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Lector", id));
    }

    private void copiar(LectorRequest req, Lector l) {
        l.setNombre(req.nombre().trim());
        l.setApellido(req.apellido().trim());
        l.setDocumento(req.documento().trim());
        l.setEmail(req.email());
        l.setTelefono(req.telefono());
    }

    private LectorResponse aResponse(Lector l) {
        boolean vigente = suscripcionService.vigenteDe(l.getId()).isPresent();
        long activos = prestamoRepository.countByLectorIdAndEstado(l.getId(), EstadoPrestamo.ACTIVO);
        return new LectorResponse(l.getId(), l.getNumeroSocio(), l.getNombre(), l.getApellido(), l.getDocumento(),
                l.getEmail(), l.getTelefono(), l.getFechaAlta(), l.isActivo(), vigente, activos);
    }
}
