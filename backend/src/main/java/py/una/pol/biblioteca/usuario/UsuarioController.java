package py.una.pol.biblioteca.usuario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.RolResponse;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioActualizarRequest;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioCrearRequest;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioResponse;

import java.net.URI;
import java.util.List;

/** Gestión de usuarios del sistema. Solo para ADMINISTRADOR (ver SecurityConfig). */
@Tag(name = "Usuarios", description = "Usuarios del personal y sus roles (solo administrador)")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Listar usuarios")
    @GetMapping("/usuarios")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Ver un usuario")
    @GetMapping("/usuarios/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @Operation(summary = "Crear usuario")
    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCrearRequest req) {
        UsuarioResponse creado = usuarioService.crear(req);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Modificar usuario (datos, roles, activo, contraseña opcional)")
    @PutMapping("/usuarios/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioActualizarRequest req,
                                      @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.actualizar(id, req, jwt.getSubject());
    }

    @Operation(summary = "Eliminar usuario")
    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        usuarioService.eliminar(id, jwt.getSubject());
    }

    @Operation(summary = "Listar los roles disponibles")
    @GetMapping("/roles")
    public List<RolResponse> roles() {
        return usuarioService.listarRoles();
    }
}
