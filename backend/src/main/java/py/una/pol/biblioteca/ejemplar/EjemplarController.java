package py.una.pol.biblioteca.ejemplar;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.EjemplarResponse;
import py.una.pol.biblioteca.ejemplar.EjemplarDtos.ResultadoUbicacion;

import java.util.List;

/**
 * Ejemplares. El alta se hace desde /api/libros/{id}/ejemplares (ver LibroController).
 * Los ejemplares no se eliminan: se retiran.
 */
@Tag(name = "Ejemplares")
@RestController
@RequestMapping("/api/ejemplares")
@RequiredArgsConstructor
public class EjemplarController {

    private final EjemplarService ejemplarService;

    @Operation(summary = "Listar ejemplares", description = "Filtro opcional por estado, ej.: ?estado=PENDIENTE_UBICACION")
    @GetMapping
    public List<EjemplarResponse> listar(@RequestParam(required = false) EstadoEjemplar estado) {
        return ejemplarService.listar(estado);
    }

    @Operation(summary = "Ver un ejemplar")
    @GetMapping("/{id}")
    public EjemplarResponse obtener(@PathVariable Long id) {
        return ejemplarService.obtener(id);
    }

    @Operation(summary = "Reintentar la ubicación de todos los ejemplares pendientes")
    @PostMapping("/ubicar-pendientes")
    public ResultadoUbicacion ubicarPendientes() {
        return ejemplarService.ubicarPendientes();
    }

    @Operation(summary = "Marcar un ejemplar disponible como dañado")
    @PostMapping("/{id}/danado")
    public EjemplarResponse marcarDanado(@PathVariable Long id) {
        return ejemplarService.marcarDanado(id);
    }

    @Operation(summary = "Retirar un ejemplar dañado o pendiente (libera su lugar)")
    @PostMapping("/{id}/retirar")
    public EjemplarResponse retirar(@PathVariable Long id) {
        return ejemplarService.retirar(id);
    }
}
