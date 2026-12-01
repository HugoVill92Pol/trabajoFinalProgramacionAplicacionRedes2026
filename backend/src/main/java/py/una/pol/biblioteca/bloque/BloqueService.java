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

/**
 * Lógica de negocio de los bloques (sectores con filas donde se guardan los ejemplares).
 * Reglas principales: código único, rango CDD válido y sin superponerse con otros bloques activos,
 * y no se cambia la estructura de un bloque que ya tiene ejemplares.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BloqueService {

    /** Acceso a la tabla bloque. */
    private final BloqueRepository bloqueRepository;
    /** Acceso a ejemplares (para saber si el bloque tiene libros y calcular la ocupación de las filas). */
    private final EjemplarRepository ejemplarRepository;

    /** Todos los bloques ordenados por rango CDD, con la ocupación de cada fila. */
    public List<BloqueResponse> listar() {
        return bloqueRepository.findAllByOrderByCddInicioAsc().stream().map(this::aResponse).toList();
    }

    /** Un bloque por id (404 si no existe). */
    public BloqueResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /** Crea un bloque activo. El código se guarda en mayúsculas. */
    @Transactional
    public BloqueResponse crear(BloqueRequest req) {
        if (bloqueRepository.existsByCodigoIgnoreCase(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un bloque con el código " + req.codigo());
        }
        validarRango(req.cddInicio(), req.cddFin());
        // -1L: al crear no hay que excluir ningún bloque de la comparación (ningún id es -1).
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

        // tieneEjemplares: hay ejemplares guardados en este bloque.
        boolean tieneEjemplares = ejemplarRepository.countByBloqueId(id) > 0;
        // cambiaEstructura: cambia algo que podría dejar a esos ejemplares "fuera de lugar".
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

        // quedaActivo: estado final; si el request no trae "activo", se mantiene el actual.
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

    /** Elimina un bloque, solo si no tiene ejemplares asignados. */
    @Transactional
    public void eliminar(Long id) {
        Bloque b = buscar(id);
        if (ejemplarRepository.countByBloqueId(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar un bloque que tiene ejemplares asignados");
        }
        bloqueRepository.delete(b);
    }

    /** Busca la entidad o lanza 404. */
    private Bloque buscar(Long id) {
        return bloqueRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Bloque", id));
    }

    /** Verifica que el rango sea coherente: fin >= inicio. */
    private void validarRango(BigDecimal inicio, BigDecimal fin) {
        if (fin.compareTo(inicio) < 0) {
            throw new ReglaNegocioException("El fin del rango CDD debe ser mayor o igual al inicio");
        }
    }

    /** Copia del request a la entidad el rango CDD y las medidas de las filas. */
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
        // porFila: número de fila -> [numeroFila, espacioOcupado (suma de grosores), cantidadEjemplares].
        // La consulta solo devuelve filas que tienen algún ejemplar.
        Map<Integer, Object[]> porFila = new HashMap<>();
        for (Object[] fila : ejemplarRepository.ocupacionPorFila(b.getId(), EstadoEjemplar.OCUPAN_ESPACIO)) {
            porFila.put((Integer) fila[0], fila);
        }
        List<FilaResponse> filas = new ArrayList<>(); // una entrada por cada fila del bloque, incluso vacías
        long total = 0;        // total de ejemplares del bloque
        boolean lleno = true;  // pasa a false si alguna fila tiene espacio libre
        for (int n = 1; n <= b.getCantidadFilas(); n++) {
            Object[] datos = porFila.get(n); // null = fila vacía
            BigDecimal ocupado = datos == null ? BigDecimal.ZERO : (BigDecimal) datos[1];
            long cantidad = datos == null ? 0 : (Long) datos[2];
            BigDecimal libre = b.getAnchuraFila().subtract(ocupado); // largo de fila - lo ocupado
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
