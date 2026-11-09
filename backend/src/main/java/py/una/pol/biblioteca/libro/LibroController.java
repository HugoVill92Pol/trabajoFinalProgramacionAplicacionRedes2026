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

@Tag(name = "Libros")
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final LibroService libroService;
    private final EjemplarService ejemplarService;

    @Operation(summary = "Listar libros", description = "Búsqueda opcional por título, autor o ISBN con ?q=")
    @GetMapping
    public List<LibroResponse> listar(@RequestParam(required = false) String q) {
        return libroService.listar(q);
    }

    @Operation(summary = "Ver un libro con su stock calculado")
    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return libroService.obtener(id);
    }

    @Operation(summary = "Crear libro")
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest req) {
        LibroResponse creado = libroService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    @Operation(summary = "Modificar libro")
    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest req) {
        return libroService.actualizar(id, req);
    }

    @Operation(summary = "Eliminar libro (solo si no tiene ejemplares)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
    }

    @Operation(summary = "Listar los ejemplares de un libro")
    @GetMapping("/{id}/ejemplares")
    public List<EjemplarResponse> ejemplares(@PathVariable Long id) {
        return ejemplarService.listarPorLibro(id);
    }

    @Operation(summary = "Registrar ejemplares del libro", description = "Cada ejemplar se ubica automáticamente si hay lugar; si no, queda pendiente")
    @PostMapping("/{id}/ejemplares")
    @ResponseStatus(HttpStatus.CREATED)
    public List<EjemplarResponse> registrarEjemplares(@PathVariable Long id,
                                                      @Valid @RequestBody EjemplaresCrearRequest req) {
        return ejemplarService.registrar(id, req.cantidad());
    }
}
