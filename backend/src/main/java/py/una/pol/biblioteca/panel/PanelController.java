package py.una.pol.biblioteca.panel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint del panel de inicio (/api/panel). Accesible para cualquier usuario autenticado. */
@Tag(name = "Panel")
@RestController
@RequestMapping("/api/panel")
@RequiredArgsConstructor
public class PanelController {

    /** Calcula los números del panel (inyectado por constructor gracias a @RequiredArgsConstructor). */
    private final PanelService panelService;

    // GET /api/panel
    @Operation(summary = "Resumen general: préstamos, suscripciones, pendientes y libros bajo stock mínimo")
    @GetMapping
    public PanelService.PanelResponse resumen() {
        return panelService.resumen();
    }
}
