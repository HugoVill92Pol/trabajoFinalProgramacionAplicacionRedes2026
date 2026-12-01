package py.una.pol.biblioteca.prestamo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.DevolucionRequest;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.FiltroPrestamo;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.PrestamoRequest;
import py.una.pol.biblioteca.prestamo.PrestamoDtos.PrestamoResponse;

import java.util.List;

/** Endpoints REST de préstamos (/api/prestamos). Solo ADMINISTRADOR y GESTOR_MEMBRESIAS. */
@Tag(name = "Préstamos")
@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
public class PrestamoController {

    /** Lógica de préstamos (inyectada por constructor gracias a @RequiredArgsConstructor). */
    private final PrestamoService prestamoService;

    // GET /api/prestamos
    @Operation(summary = "Listar préstamos", description = "Filtro opcional: ?filtro=ACTIVO | VENCIDO | DEVUELTO")
    @GetMapping
    public List<PrestamoResponse> listar(@RequestParam(required = false) FiltroPrestamo filtro) {
        return prestamoService.listar(filtro);
    }

    // GET /api/prestamos/{id}
    @Operation(summary = "Ver un préstamo")
    @GetMapping("/{id}")
    public PrestamoResponse obtener(@PathVariable Long id) {
        return prestamoService.obtener(id);
    }

    // POST /api/prestamos
    @Operation(summary = "Registrar un préstamo")
    @PostMapping
    public ResponseEntity<PrestamoResponse> registrar(@Valid @RequestBody PrestamoRequest req) {
        PrestamoResponse creado = prestamoService.registrar(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    // POST /api/prestamos/{id}/devolucion
    @Operation(summary = "Registrar la devolución (calcula la multa si hay retraso)")
    @PostMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id, @Valid @RequestBody DevolucionRequest req) {
        return prestamoService.devolver(id, req);
    }
}
