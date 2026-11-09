package py.una.pol.biblioteca.bloque;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.bloque.BloqueDtos.BloqueRequest;
import py.una.pol.biblioteca.bloque.BloqueDtos.BloqueResponse;
import py.una.pol.biblioteca.bloque.BloqueDtos.FilaResponse;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.ejemplar.EjemplarRepository;
import py.una.pol.biblioteca.ejemplar.EstadoEjemplar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BloqueService {

    private final BloqueRepository bloqueRepository;
    private final EjemplarRepository ejemplarRepository;

    public List<BloqueResponse> listar() {
        return bloqueRepository.findAllByOrderByCddInicioAsc().stream().map(this::aResponse).toList();
    }

    public BloqueResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    @Transactional
    public BloqueResponse crear(BloqueRequest req) {
        if (bloqueRepository.existsByCodigoIgnoreCase(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un bloque con el código " + req.codigo());
        }
        validarRango(req.cddInicio(), req.cddFin());
        if (bloqueRepository.existeSuperposicion(req.cddInicio(), req.cddFin(), -1L)) {
            throw new ReglaNegocioException("El rango CDD se superpone con el de otro bloque activo");
        }
        Bloque b = new Bloque();
        b.setCodigo(req.codigo().trim().toUpperCase());
        b.setUbicacion(req.ubicacion());
        copiarRangoYDimensiones(req, b);
        b.setActivo(true);
        return aResponse(bloqueRepository.save(b));
    }

    /**
     * Reglas al modificar:
     * - rango CDD, filas y dimensiones solo si el bloque no tiene ejemplares asignados;
     * - desactivar solo si no tiene ejemplares asignados;
     * - si queda activo, su rango no puede superponerse con otro bloque activo.
     */
    @Transactional
    public BloqueResponse actualizar(Long id, BloqueRequest req) {
        Bloque b = buscar(id);
        if (bloqueRepository.existsByCodigoIgnoreCaseAndIdNot(req.codigo(), id)) {
            throw new ReglaNegocioException("Ya existe otro bloque con el código " + req.codigo());
        }
        validarRango(req.cddInicio(), req.cddFin());

        boolean tieneEjemplares = ejemplarRepository.countByBloqueId(id) > 0;
        boolean cambiaEstructura = req.cddInicio().compareTo(b.getCddInicio()) != 0
                || req.cddFin().compareTo(b.getCddFin()) != 0
                || req.cantidadFilas() != b.getCantidadFilas()
                || req.anchuraFila().compareTo(b.getAnchuraFila()) != 0
                || req.alturaFila().compareTo(b.getAlturaFila()) != 0
                || req.profundidadFila().compareTo(b.getProfundidadFila()) != 0;
        if (tieneEjemplares && cambiaEstructura) {
            throw new ReglaNegocioException(
                    "El bloque tiene ejemplares asignados: no se puede cambiar su rango CDD, filas ni dimensiones");
        }

        boolean quedaActivo = req.activo() == null ? b.isActivo() : req.activo();
        if (b.isActivo() && !quedaActivo && tieneEjemplares) {
            throw new ReglaNegocioException("No se puede desactivar un bloque que tiene ejemplares asignados");
        }
        if (quedaActivo && bloqueRepository.existeSuperposicion(req.cddInicio(), req.cddFin(), id)) {
            throw new ReglaNegocioException("El rango CDD se superpone con el de otro bloque activo");
        }

        b.setCodigo(req.codigo().trim().toUpperCase());
        b.setUbicacion(req.ubicacion());
        copiarRangoYDimensiones(req, b);
        b.setActivo(quedaActivo);
        return aResponse(b);
    }

    @Transactional
    public void eliminar(Long id) {
        Bloque b = buscar(id);
        if (ejemplarRepository.countByBloqueId(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar un bloque que tiene ejemplares asignados");
        }
        bloqueRepository.delete(b);
    }

    private Bloque buscar(Long id) {
        return bloqueRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Bloque", id));
    }

    private void validarRango(BigDecimal inicio, BigDecimal fin) {
        if (fin.compareTo(inicio) < 0) {
            throw new ReglaNegocioException("El fin del rango CDD debe ser mayor o igual al inicio");
        }
    }

    private void copiarRangoYDimensiones(BloqueRequest req, Bloque b) {
        b.setCddInicio(req.cddInicio());
        b.setCddFin(req.cddFin());
        b.setCantidadFilas(req.cantidadFilas());
        b.setAnchuraFila(req.anchuraFila());
        b.setAlturaFila(req.alturaFila());
        b.setProfundidadFila(req.profundidadFila());
    }

    /** Calcula la ocupación de cada fila a partir de los ejemplares que ocupan espacio. */
    private BloqueResponse aResponse(Bloque b) {
        Map<Integer, Object[]> porFila = new HashMap<>();
        for (Object[] fila : ejemplarRepository.ocupacionPorFila(b.getId(), EstadoEjemplar.OCUPAN_ESPACIO)) {
            porFila.put((Integer) fila[0], fila);
        }
        List<FilaResponse> filas = new ArrayList<>();
        long total = 0;
        boolean lleno = true;
        for (int n = 1; n <= b.getCantidadFilas(); n++) {
            Object[] datos = porFila.get(n);
            BigDecimal ocupado = datos == null ? BigDecimal.ZERO : (BigDecimal) datos[1];
            long cantidad = datos == null ? 0 : (Long) datos[2];
            BigDecimal libre = b.getAnchuraFila().subtract(ocupado);
            filas.add(new FilaResponse(n, ocupado, libre, cantidad));
            total += cantidad;
            if (libre.signum() > 0) {
                lleno = false;
            }
        }
        return new BloqueResponse(b.getId(), b.getCodigo(), b.getUbicacion(), b.getCddInicio(), b.getCddFin(),
                b.getCantidadFilas(), b.getAnchuraFila(), b.getAlturaFila(), b.getProfundidadFila(), b.isActivo(),
                total, lleno, filas);
    }
}
