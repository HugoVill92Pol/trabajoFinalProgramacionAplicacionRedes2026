package py.una.pol.biblioteca.libro;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.EjemplarResponse;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.EjemplaresCrearRequest;
import py.una.pol.biblioteca.ejemplar.EjemplarService;
import py.una.pol.biblioteca.libro.LibroDtos.LibroRequest;
import py.una.pol.biblioteca.libro.LibroDtos.LibroResponse;

import java.util.List;

/**
 * Endpoints REST de libros (/api/libros). El controller solo recibe la petición HTTP,
 * valida el cuerpo y delega en el service; no contiene lógica de negocio.
 *
 *  - @Tag / @Operation: textos que aparecen en la documentación Swagger (/swagger-ui.html).
 *  - @RestController: cada método devuelve un objeto que Spring convierte a JSON.
 *  - @RequestMapping: prefijo común de todas las URLs de esta clase.
 *  - @Valid: aplica las validaciones declaradas en el record del request (@NotBlank, @Size...);
 *    si fallan, se responde 400 con el detalle por campo (ver GlobalExceptionHandler).
 *  - Los permisos por rol NO están acá: se configuran en SecurityConfig.
 */
@Tag(name = "Libros")
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    /** Lógica de libros. */
    private final LibroService libroService;
    /** Lógica de ejemplares (para las sub-rutas /{id}/ejemplares). */
    private final EjemplarService ejemplarService;

    /** GET /api/libros?q=texto — lista o busca libros. @RequestParam(required=false): q es opcional. */
    @Operation(summary = "Listar libros", description = "Búsqueda opcional por título, autor o ISBN con ?q=")
    @GetMapping
    public List<LibroResponse> listar(@RequestParam(required = false) String q) {
        return libroService.listar(q);
    }

    /** GET /api/libros/{id} — @PathVariable toma el {id} de la URL. */
    @Operation(summary = "Ver un libro con su stock calculado")
    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return libroService.obtener(id);
    }

    /**
     * POST /api/libros — crea un libro. Responde 201 Created con la cabecera Location
     * apuntando a la URL del recurso nuevo (ej: /api/libros/15), como recomienda REST.
     */
    @Operation(summary = "Crear libro")
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest req) {
        LibroResponse creado = libroService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    /** PUT /api/libros/{id} — modifica un libro. */
    @Operation(summary = "Modificar libro")
    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest req) {
        return libroService.actualizar(id, req);
    }

    /** DELETE /api/libros/{id} — responde 204 No Content (sin cuerpo) si se eliminó. */
    @Operation(summary = "Eliminar libro (solo si no tiene ejemplares)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
    }

    /** GET /api/libros/{id}/ejemplares — copias físicas del libro. */
    @Operation(summary = "Listar los ejemplares de un libro")
    @GetMapping("/{id}/ejemplares")
    public List<EjemplarResponse> ejemplares(@PathVariable Long id) {
        return ejemplarService.listarPorLibro(id);
    }

    /** POST /api/libros/{id}/ejemplares — da de alta N copias; responde 201 con la lista creada. */
    @Operation(summary = "Registrar ejemplares del libro", description = "Cada ejemplar se ubica automáticamente si hay lugar; si no, queda pendiente")
    @PostMapping("/{id}/ejemplares")
    @ResponseStatus(HttpStatus.CREATED)
    public List<EjemplarResponse> registrarEjemplares(@PathVariable Long id,
                                                      @Valid @RequestBody EjemplaresCrearRequest req) {
        return ejemplarService.registrar(id, req.cantidad());
    }
}
