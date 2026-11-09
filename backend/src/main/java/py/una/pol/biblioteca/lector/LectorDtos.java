package py.una.pol.biblioteca.lector;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class LectorDtos {

    private LectorDtos() {
    }

    /**
     * Alta y modificación de lector. {@code activo} solo se usa al modificar (en el alta siempre queda activo).
     */
    public record LectorRequest(
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank @Size(max = 20) @Pattern(regexp = "[0-9A-Za-z.-]+", message = "solo letras, números, puntos o guiones")
            String documento,
            @Email @Size(max = 120) String email,
            @Size(max = 30) String telefono,
            Boolean activo) {
    }

    /**
     * Respuesta con los datos del lector y un resumen de su situación actual
     * (si tiene suscripción vigente y cuántos préstamos activos tiene).
     */
    public record LectorResponse(
            Long id,
            String numeroSocio,
            String nombre,
            String apellido,
            String documento,
            String email,
            String telefono,
            LocalDate fechaAlta,
            boolean activo,
            boolean suscripcionVigente,
            long prestamosActivos) {
    }
}
