package py.una.pol.biblioteca.bloque;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import py.una.pol.biblioteca.bloque.BloqueDtos.BloqueRequest;
import py.una.pol.biblioteca.bloque.BloqueDtos.BloqueResponse;

import java.util.List;

/** Endpoints REST de bloques (/api/bloques). Solo ADMINISTRADOR y GESTOR_INVENTARIO (ver SecurityConfig). */
@Tag(name = "Bloques")
@RestController
@RequestMapping("/api/bloques")
@RequiredArgsConstructor
public class BloqueController {

    /** Lógica de bloques (inyectada por constructor gracias a @RequiredArgsConstructor). */
    private final BloqueService bloqueService;

    // GET /api/bloques
    @Operation(summary = "Listar bloques con su ocupación")
    @GetMapping
    public List<BloqueResponse> listar() {
        return bloqueService.listar();
    }

    // GET /api/bloques/{id}
    @Operation(summary = "Ver un bloque con la ocupación de cada fila")
    @GetMapping("/{id}")
    public BloqueResponse obtener(@PathVariable Long id) {
        return bloqueService.obtener(id);
    }

    // POST /api/bloques
    @Operation(summary = "Crear bloque")
    @PostMapping
    public ResponseEntity<BloqueResponse> crear(@Valid @RequestBody BloqueRequest req) {
        BloqueResponse creado = bloqueService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    // PUT /api/bloques/{id}
    @Operation(summary = "Modificar bloque")
    @PutMapping("/{id}")
    public BloqueResponse actualizar(@PathVariable Long id, @Valid @RequestBody BloqueRequest req) {
        return bloqueService.actualizar(id, req);
    }

    // DELETE /api/bloques/{id}
    @Operation(summary = "Eliminar bloque (solo si no tiene ejemplares)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        bloqueService.eliminar(id);
    }
}
