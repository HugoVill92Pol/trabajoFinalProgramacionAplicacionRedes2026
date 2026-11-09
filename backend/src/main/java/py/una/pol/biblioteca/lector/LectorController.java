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

@Tag(name = "Lectores")
@RestController
@RequestMapping("/api/lectores")
@RequiredArgsConstructor
public class LectorController {

    private final LectorService lectorService;
    private final SuscripcionService suscripcionService;
    private final PrestamoService prestamoService;

    @Operation(summary = "Listar lectores", description = "Búsqueda opcional con ?q= (nombre, apellido, documento o n.º de socio)")
    @GetMapping
    public List<LectorResponse> listar(@RequestParam(required = false) String q) {
        return lectorService.listar(q);
    }

    @Operation(summary = "Ver un lector")
    @GetMapping("/{id}")
    public LectorResponse obtener(@PathVariable Long id) {
        return lectorService.obtener(id);
    }

    @Operation(summary = "Crear lector")
    @PostMapping
    public ResponseEntity<LectorResponse> crear(@Valid @RequestBody LectorRequest req) {
        LectorResponse creado = lectorService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    @Operation(summary = "Modificar lector")
    @PutMapping("/{id}")
    public LectorResponse actualizar(@PathVariable Long id, @Valid @RequestBody LectorRequest req) {
        return lectorService.actualizar(id, req);
    }

    @Operation(summary = "Eliminar lector (solo si no tiene historial)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        lectorService.eliminar(id);
    }

    @Operation(summary = "Suscripciones del lector (con sus pagos)")
    @GetMapping("/{id}/suscripciones")
    public List<SuscripcionResponse> suscripciones(@PathVariable Long id) {
        lectorService.obtener(id); // 404 si no existe
        return suscripcionService.listarPorLector(id);
    }

    @Operation(summary = "Préstamos del lector")
    @GetMapping("/{id}/prestamos")
    public List<PrestamoResponse> prestamos(@PathVariable Long id) {
        lectorService.obtener(id); // 404 si no existe
        return prestamoService.listarPorLector(id);
    }
}
