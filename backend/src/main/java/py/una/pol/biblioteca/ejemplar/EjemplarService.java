package py.una.pol.biblioteca.ejemplar;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.bloque.BloqueRepository;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.EjemplarResponse;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.ResultadoUbicacion;
import py.una.pol.biblioteca.libro.Libro;
import py.una.pol.biblioteca.libro.LibroRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de negocio de los ejemplares: alta de copias con ubicación automática en bloque/fila,
 * reubicación de pendientes y cambios de estado (dañado, retirado).
 * La regla de "dónde cabe" está en ReglasUbicacion; los cambios de estado, en la entidad Ejemplar.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EjemplarService {

    /** Acceso a la tabla ejemplar. */
    private final EjemplarRepository ejemplarRepository;
    /** Acceso a libros (para validar que el libro exista). */
    private final LibroRepository libroRepository;
    /** Acceso a bloques (para encontrar el bloque que cubre la CDD del libro). */
    private final BloqueRepository bloqueRepository;

    /** Lista todos los ejemplares, o solo los de un estado si se indica (estado null = todos). */
    public List<EjemplarResponse> listar(EstadoEjemplar estado) {
        List<Ejemplar> ejemplares = estado == null
                ? ejemplarRepository.findAllByOrderByCodigoAsc()
                : ejemplarRepository.findByEstadoOrderByFechaIngresoAscIdAsc(estado);
        return ejemplares.stream().map(EjemplarResponse::de).toList();
    }

    /** Ejemplares de un libro (404 si el libro no existe). */
    public List<EjemplarResponse> listarPorLibro(Long libroId) {
        if (!libroRepository.existsById(libroId)) {
            throw new RecursoNoEncontradoException("Libro", libroId);
        }
        return ejemplarRepository.findByLibroIdOrderByCodigoAsc(libroId).stream().map(EjemplarResponse::de).toList();
    }

    /** Un ejemplar por id, como DTO. */
    public EjemplarResponse obtener(Long id) {
        return EjemplarResponse.de(buscar(id));
    }

    /** Devuelve la entidad (no el DTO); es público porque lo usa también PrestamoService. 404 si no existe. */
    public Ejemplar buscar(Long id) {
        return ejemplarRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Ejemplar", id));
    }

    /** Busca la entidad por código (ej "EJ-000012"); lo usa PrestamoService al registrar un préstamo. */
    public Ejemplar buscarPorCodigo(String codigo) {
        return ejemplarRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un ejemplar con el código " + codigo));
    }

    /**
     * Registra {@code cantidad} ejemplares nuevos del libro e intenta ubicar cada uno automáticamente.
     * Los que no caben quedan PENDIENTE_UBICACION con su motivo.
     */
    @Transactional
    public List<EjemplarResponse> registrar(Long libroId, int cantidad) {
        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro", libroId));
        List<EjemplarResponse> creados = new ArrayList<>(); // lo que se devuelve al frontend
        for (int i = 0; i < cantidad; i++) {
            Ejemplar e = new Ejemplar();
            e.setLibro(libro);
            // Código con formato EJ-000001, tomado de una secuencia de PostgreSQL (nunca se repite).
            e.setCodigo(String.format("EJ-%06d", ejemplarRepository.siguienteCodigo()));
            e.setFechaIngreso(LocalDate.now());
            intentarUbicar(e);
            creados.add(EjemplarResponse.de(e));
        }
        return creados;
    }

    /** Vuelve a intentar ubicar todos los pendientes, del más antiguo al más nuevo. */
    @Transactional
    public ResultadoUbicacion ubicarPendientes() {
        List<Ejemplar> pendientes = ejemplarRepository.findByEstadoOrderByFechaIngresoAscIdAsc(
                EstadoEjemplar.PENDIENTE_UBICACION);
        int ubicados = 0; // cuántos se lograron ubicar en esta pasada
        // siguenPendientes: los que todavía no caben en ningún lado
        List<EjemplarResponse> siguenPendientes = new ArrayList<>();
        for (Ejemplar e : pendientes) {
            if (intentarUbicar(e)) {
                ubicados++;
            } else {
                siguenPendientes.add(EjemplarResponse.de(e));
            }
        }
        return new ResultadoUbicacion(ubicados, siguenPendientes);
    }

    /** Marca un ejemplar DISPONIBLE como DANADO (la validación de estado la hace la entidad). */
    @Transactional
    public EjemplarResponse marcarDanado(Long id) {
        Ejemplar e = buscar(id);
        e.marcarDanado();
        return EjemplarResponse.de(e);
    }

    /** Retira un ejemplar DANADO o PENDIENTE_UBICACION; libera su lugar en la fila. */
    @Transactional
    public EjemplarResponse retirar(Long id) {
        Ejemplar e = buscar(id);
        e.retirar();
        return EjemplarResponse.de(e);
    }

    /**
     * Aplica la regla de ubicación al ejemplar y lo guarda.
     * Se usa saveAndFlush para que el próximo cálculo de ocupación ya tenga en cuenta este ejemplar.
     *
     * @return true si quedó ubicado
     */
    private boolean intentarUbicar(Ejemplar e) {
        Libro libro = e.getLibro();
        // bloque: el bloque activo cuyo rango CDD incluye la clasificación del libro (o null).
        Bloque bloque = bloqueRepository.findActivoParaCdd(libro.getClasificacionCdd()).orElse(null);
        // ocupado: espacio ya usado en cada fila de ese bloque.
        Map<Integer, BigDecimal> ocupado = bloque == null ? Map.of() : ocupadoPorFila(bloque.getId());

        // r: fila elegida o motivo por el que no cabe.
        ReglasUbicacion.Resultado r = ReglasUbicacion.ubicar(libro, bloque, ocupado);
        if (r.ubicado()) {
            e.ubicar(bloque, r.fila());
        } else {
            e.quedarPendiente(r.motivo());
        }
        ejemplarRepository.saveAndFlush(e);
        return r.ubicado();
    }

    /** Convierte el resultado de la consulta en un mapa numeroFila -> espacio ocupado (cm). */
    private Map<Integer, BigDecimal> ocupadoPorFila(Long bloqueId) {
        Map<Integer, BigDecimal> mapa = new HashMap<>();
        for (Object[] fila : ejemplarRepository.ocupacionPorFila(bloqueId, EstadoEjemplar.OCUPAN_ESPACIO)) {
            mapa.put((Integer) fila[0], (BigDecimal) fila[1]);
        }
        return mapa;
    }
}
