package py.una.pol.biblioteca.libro;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.ejemplar.EjemplarRepository;
import py.una.pol.biblioteca.ejemplar.EstadoEjemplar;
import py.una.pol.biblioteca.libro.LibroDtos.LibroRequest;
import py.una.pol.biblioteca.libro.LibroDtos.LibroResponse;

import java.util.List;

/**
 * Lógica de negocio de los libros (capa "service": entre el controller y el repository).
 *
 *  - @Service: Spring crea una instancia y la inyecta donde se necesite.
 *  - @RequiredArgsConstructor: Lombok genera un constructor con todos los campos "final";
 *    Spring lo usa para inyectar los repositorios (inyección por constructor).
 *  - @Transactional(readOnly = true): por defecto cada método corre en una transacción de solo lectura.
 *    Los métodos que escriben llevan su propio @Transactional (lectura/escritura).
 *    Dentro de una transacción, los cambios hechos con setters a una entidad se guardan solos
 *    al terminar el método (Hibernate detecta los cambios: "dirty checking").
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroService {

    /** Acceso a la tabla libro. */
    private final LibroRepository libroRepository;
    /** Acceso a la tabla ejemplar (para calcular stock y validar si se puede editar/borrar). */
    private final EjemplarRepository ejemplarRepository;

    /** Lista todos los libros, o los que coinciden con el texto (título, autor o ISBN). */
    public List<LibroResponse> listar(String texto) {
        // Sin texto -> todos ordenados por título; con texto -> búsqueda parcial.
        List<Libro> libros = (texto == null || texto.isBlank())
                ? libroRepository.findAllByOrderByTituloAsc()
                : libroRepository.buscar(texto.trim());
        // Convierte cada entidad en el DTO de respuesta (con stock calculado).
        return libros.stream().map(this::aResponse).toList();
    }

    /** Libros que tienen menos copias que su stock mínimo. Lo usa el panel de inicio. */
    public List<LibroResponse> bajoStockMinimo() {
        return libroRepository.bajoStockMinimo().stream().map(this::aResponse).toList();
    }

    /** Devuelve un libro por id, o lanza 404 si no existe. */
    public LibroResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /** Crea un libro nuevo. Rechaza con 409 Conflict si el ISBN ya está registrado. */
    @Transactional
    public LibroResponse crear(LibroRequest req) {
        if (libroRepository.existsByIsbn(req.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + req.isbn());
        }
        Libro l = new Libro();
        copiar(req, l);
        return aResponse(libroRepository.save(l)); // save hace el INSERT y devuelve la entidad con id
    }

    /**
     * Si el libro ya tiene ejemplares ubicados, no se permite cambiar su CDD ni sus dimensiones:
     * esos ejemplares quedarían en un bloque o una fila que ya no les corresponde.
     */
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest req) {
        Libro l = buscar(id);
        // El ISBN puede repetirse solo consigo mismo (por eso "IdNot").
        if (libroRepository.existsByIsbnAndIdNot(req.isbn(), id)) {
            throw new ReglaNegocioException("Ya existe otro libro con el ISBN " + req.isbn());
        }
        // cambiaUbicacion: true si cambia algún dato que influye en dónde se guarda el libro.
        // Se usa compareTo porque con BigDecimal, equals considera distinto 10.0 de 10.00.
        boolean cambiaUbicacion = req.clasificacionCdd().compareTo(l.getClasificacionCdd()) != 0
                || req.altura().compareTo(l.getAltura()) != 0
                || req.profundidad().compareTo(l.getProfundidad()) != 0
                || req.grosor().compareTo(l.getGrosor()) != 0;
        if (cambiaUbicacion && ejemplarRepository.existsByLibroIdAndBloqueIsNotNull(id)) {
            throw new ReglaNegocioException(
                    "No se puede cambiar la clasificación CDD ni las dimensiones: el libro tiene ejemplares ubicados en bloques");
        }
        copiar(req, l); // no hace falta save: la transacción guarda los cambios al terminar
        return aResponse(l);
    }

    /** Elimina un libro, solo si nunca se registraron ejemplares suyos. */
    @Transactional
    public void eliminar(Long id) {
        Libro l = buscar(id);
        if (ejemplarRepository.existsByLibroId(id)) {
            throw new ReglaNegocioException("No se puede eliminar un libro que tiene ejemplares registrados");
        }
        libroRepository.delete(l);
    }

    /** Busca la entidad por id o lanza RecursoNoEncontradoException (que se traduce a HTTP 404). */
    private Libro buscar(Long id) {
        return libroRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
    }

    /** Copia los datos del request a la entidad (usado tanto al crear como al actualizar). */
    private void copiar(LibroRequest req, Libro l) {
        l.setIsbn(req.isbn().trim());
        l.setTitulo(req.titulo().trim());
        l.setAutor(req.autor().trim());
        l.setEditorial(req.editorial());
        l.setAnioPublicacion(req.anioPublicacion());
        l.setGenero(req.genero());
        l.setIdioma(req.idioma());
        l.setClasificacionCdd(req.clasificacionCdd());
        l.setAltura(req.altura());
        l.setProfundidad(req.profundidad());
        l.setGrosor(req.grosor());
        l.setStockMinimo(req.stockMinimo());
    }

    /** El stock se calcula al momento: total = no retirados; disponible = en estado DISPONIBLE. */
    private LibroResponse aResponse(Libro l) {
        // total: copias que siguen siendo parte del inventario (incluye prestadas, dañadas y pendientes).
        long total = ejemplarRepository.countByLibroIdAndEstadoNot(l.getId(), EstadoEjemplar.RETIRADO);
        // disponible: copias que están en el estante listas para prestar.
        long disponible = ejemplarRepository.countByLibroIdAndEstado(l.getId(), EstadoEjemplar.DISPONIBLE);
        return LibroResponse.de(l, total, disponible);
    }
}
