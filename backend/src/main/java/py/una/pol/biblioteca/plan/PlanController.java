package py.una.pol.biblioteca.plan;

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
import py.una.pol.biblioteca.plan.PlanDtos.PlanRequest;
import py.una.pol.biblioteca.plan.PlanDtos.PlanResponse;

import java.util.List;

/** Endpoints REST de planes (/api/planes). Solo ADMINISTRADOR y GESTOR_MEMBRESIAS. */
@Tag(name = "Planes")
@RestController
@RequestMapping("/api/planes")
@RequiredArgsConstructor
public class PlanController {

    /** Lógica de planes (inyectada por constructor gracias a @RequiredArgsConstructor). */
    private final PlanService planService;

    // GET /api/planes
    @Operation(summary = "Listar planes", description = "Con soloActivos=true devuelve solo los que se pueden elegir en una suscripción")
    @GetMapping
    public List<PlanResponse> listar(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return planService.listar(soloActivos);
    }

    // GET /api/planes/{id}
    @Operation(summary = "Ver un plan")
    @GetMapping("/{id}")
    public PlanResponse obtener(@PathVariable Long id) {
        return planService.obtener(id);
    }

    // POST /api/planes
    @Operation(summary = "Crear plan")
    @PostMapping
    public ResponseEntity<PlanResponse> crear(@Valid @RequestBody PlanRequest req) {
        PlanResponse creado = planService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri()).body(creado);
    }

    // PUT /api/planes/{id}
    @Operation(summary = "Modificar plan")
    @PutMapping("/{id}")
    public PlanResponse actualizar(@PathVariable Long id, @Valid @RequestBody PlanRequest req) {
        return planService.actualizar(id, req);
    }

    // DELETE /api/planes/{id}
    @Operation(summary = "Eliminar plan (solo si no tiene suscripciones)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        planService.eliminar(id);
    }
}
