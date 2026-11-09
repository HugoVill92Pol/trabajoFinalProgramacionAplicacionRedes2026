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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroService {

    private final LibroRepository libroRepository;
    private final EjemplarRepository ejemplarRepository;

    /** Lista todos los libros, o los que coinciden con el texto (título, autor o ISBN). */
    public List<LibroResponse> listar(String texto) {
        List<Libro> libros = (texto == null || texto.isBlank())
                ? libroRepository.findAllByOrderByTituloAsc()
                : libroRepository.buscar(texto.trim());
        return libros.stream().map(this::aResponse).toList();
    }

    public List<LibroResponse> bajoStockMinimo() {
        return libroRepository.bajoStockMinimo().stream().map(this::aResponse).toList();
    }

    public LibroResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    @Transactional
    public LibroResponse crear(LibroRequest req) {
        if (libroRepository.existsByIsbn(req.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + req.isbn());
        }
        Libro l = new Libro();
        copiar(req, l);
        return aResponse(libroRepository.save(l));
    }

    /**
     * Si el libro ya tiene ejemplares ubicados, no se permite cambiar su CDD ni sus dimensiones:
     * esos ejemplares quedarían en un bloque o una fila que ya no les corresponde.
     */
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest req) {
        Libro l = buscar(id);
        if (libroRepository.existsByIsbnAndIdNot(req.isbn(), id)) {
            throw new ReglaNegocioException("Ya existe otro libro con el ISBN " + req.isbn());
        }
        boolean cambiaUbicacion = req.clasificacionCdd().compareTo(l.getClasificacionCdd()) != 0
                || req.altura().compareTo(l.getAltura()) != 0
                || req.profundidad().compareTo(l.getProfundidad()) != 0
                || req.grosor().compareTo(l.getGrosor()) != 0;
        if (cambiaUbicacion && ejemplarRepository.existsByLibroIdAndBloqueIsNotNull(id)) {
            throw new ReglaNegocioException(
                    "No se puede cambiar la clasificación CDD ni las dimensiones: el libro tiene ejemplares ubicados en bloques");
        }
        copiar(req, l);
        return aResponse(l);
    }

    @Transactional
    public void eliminar(Long id) {
        Libro l = buscar(id);
        if (ejemplarRepository.existsByLibroId(id)) {
            throw new ReglaNegocioException("No se puede eliminar un libro que tiene ejemplares registrados");
        }
        libroRepository.delete(l);
    }

    private Libro buscar(Long id) {
        return libroRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
    }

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
        long total = ejemplarRepository.countByLibroIdAndEstadoNot(l.getId(), EstadoEjemplar.RETIRADO);
        long disponible = ejemplarRepository.countByLibroIdAndEstado(l.getId(), EstadoEjemplar.DISPONIBLE);
        return LibroResponse.de(l, total, disponible);
    }
}
