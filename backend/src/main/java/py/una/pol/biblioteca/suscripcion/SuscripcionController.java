package py.una.pol.biblioteca.suscripcion;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.PagoRequest;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.PagoResponse;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.SuscripcionCrearRequest;
import py.una.pol.biblioteca.suscripcion.SuscripcionDtos.SuscripcionResponse;

@Tag(name = "Suscripciones y pagos")
@RestController
@RequestMapping("/api/suscripciones")
@RequiredArgsConstructor
public class SuscripcionController {

    private final SuscripcionService suscripcionService;

    @Operation(summary = "Crear suscripción con su primer pago")
    @PostMapping
    public ResponseEntity<SuscripcionResponse> crear(@Valid @RequestBody SuscripcionCrearRequest req) {
        SuscripcionResponse creada = suscripcionService.crear(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri()).body(creada);
    }

    @Operation(summary = "Ver una suscripción con sus pagos")
    @GetMapping("/{id}")
    public SuscripcionResponse obtener(@PathVariable Long id) {
        return suscripcionService.obtener(id);
    }

    @Operation(summary = "Registrar un pago (extiende el vencimiento)")
    @PostMapping("/{id}/pagos")
    @ResponseStatus(HttpStatus.CREATED)
    public PagoResponse pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest req) {
        return suscripcionService.registrarPago(id, req);
    }

    @Operation(summary = "Cancelar la suscripción")
    @PostMapping("/{id}/cancelar")
    public SuscripcionResponse cancelar(@PathVariable Long id) {
        return suscripcionService.cancelar(id);
    }
}
