package py.una.pol.biblioteca.lector;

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
import py.una.pol.biblioteca.lector.LectorDtos.LectorRequest;
import py.una.pol.biblioteca.lector.LectorDtos.LectorResponse;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.PrestamoResponse;
import py.una.pol.biblioteca.prestamo.PrestamoService;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.SuscripcionResponse;
import py.una.pol.biblioteca.suscripcion.SuscripcionService;

import java.util.List;

/** Endpoints REST de lectores (/api/lectores). Solo ADMINISTRADOR y GESTOR_MEMBRESIAS. */
@Tag(name = "Lectores")
@RestController
@RequestMapping("/api/lectores")
@RequiredArgsConstructor
public class LectorController {

    /** Lógica de lectores (Spring lo inyecta por constructor gracias a @RequiredArgsConstructor). */
    private final LectorService lectorService;
    /** Para GET /{id}/suscripciones (historial de membresías del lector). */
    private final SuscripcionService suscripcionService;
    /** Para GET /{id}/prestamos (historial de préstamos del lector). */
    private final PrestamoService prestamoService;

    // GET /api/lectores
    @Operation(summary = "Listar lectores", description = "Búsqueda opcional con ?q= (nombre, apellido, documento o n.º de socio)")
    @GetMapping
    public List<LectorResponse> listar(@RequestParam(required = false) String q) {
        return lectorService.listar(q);
    }

    // GET /api/lectores/{id}
    @Operation(summary = "Ver un lector")
    @GetMapping("/{id}")
    public LectorResponse obtener(@PathVariable Long id) {
        return lectorService.obtener(id);
    }

    // POST /api/lectores
    @Operation(summary = "Crear lector")
    @PostMapping
    public ResponseEntity<LectorResponse> crear(@Valid @RequestBody LectorRequest req) {
        LectorResponse creado = lectorService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    // PUT /api/lectores/{id}
    @Operation(summary = "Modificar lector")
    @PutMapping("/{id}")
    public LectorResponse actualizar(@PathVariable Long id, @Valid @RequestBody LectorRequest req) {
        return lectorService.actualizar(id, req);
    }

    // DELETE /api/lectores/{id}
    @Operation(summary = "Eliminar lector (solo si no tiene historial)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        lectorService.eliminar(id);
    }

    // GET /api/lectores/{id}/suscripciones
    @Operation(summary = "Suscripciones del lector (con sus pagos)")
    @GetMapping("/{id}/suscripciones")
    public List<SuscripcionResponse> suscripciones(@PathVariable Long id) {
        lectorService.obtener(id); // 404 si no existe
        return suscripcionService.listarPorLector(id);
    }

    // GET /api/lectores/{id}/prestamos
    @Operation(summary = "Préstamos del lector")
    @GetMapping("/{id}/prestamos")
    public List<PrestamoResponse> prestamos(@PathVariable Long id) {
        lectorService.obtener(id); // 404 si no existe
        return prestamoService.listarPorLector(id);
    }
}
