package py.una.pol.biblioteca.usuario;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.pol.biblioteca.common.RecursoNoEncontradoException;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.RolResponse;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioActualizarRequest;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioCrearRequest;
import py.una.pol.biblioteca.usuario.dto.UsuarioDtos.UsuarioResponse;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lógica de negocio de los usuarios del sistema (alta, edición, baja) con sus reglas de seguridad:
 * nadie se cambia sus propios roles ni se desactiva/elimina, y siempre queda al menos un admin activo.
 * Por defecto los métodos son de solo lectura; los que escriben llevan @Transactional propio.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    /** Acceso a la tabla usuario. */
    private final UsuarioRepository usuarioRepository;
    /** Acceso a la tabla rol (para convertir nombres de rol en entidades). */
    private final RolRepository rolRepository;
    /** BCrypt, para guardar la contraseña como hash. */
    private final PasswordEncoder passwordEncoder;

    /** Lista todos los usuarios ordenados por nombre de usuario (sin distinguir mayúsculas). */
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .sorted((a, b) -> a.getNombreUsuario().compareToIgnoreCase(b.getNombreUsuario()))
                .map(UsuarioResponse::de)
                .toList();
    }

    /** Un usuario por id (404 si no existe). */
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    /** Todos los roles disponibles. */
    public List<RolResponse> listarRoles() {
        return rolRepository.findAll().stream().map(RolResponse::de).toList();
    }

    /** Crea un usuario activo. Rechaza (409) si el nombre de usuario o el email ya existen. */
    @Transactional
    public UsuarioResponse crear(UsuarioCrearRequest req) {
        if (usuarioRepository.existsByNombreUsuario(req.nombreUsuario())) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre '" + req.nombreUsuario() + "'");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ReglaNegocioException("Ya existe un usuario con el email '" + req.email() + "'");
        }
        Usuario u = new Usuario();
        u.setNombreUsuario(req.nombreUsuario());
        u.setContrasena(passwordEncoder.encode(req.contrasena())); // se guarda el hash, no la contraseña
        u.setNombre(req.nombre());
        u.setApellido(req.apellido());
        u.setEmail(req.email());
        u.setActivo(true);
        u.setRoles(resolverRoles(req.roles()));
        return UsuarioResponse.de(usuarioRepository.save(u));
    }

    /**
     * Modifica un usuario. {@code nombreUsuarioActor} es quien hace la petición (sale del token).
     */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioActualizarRequest req, String nombreUsuarioActor) {
        Usuario u = buscar(id);
        // nuevosRoles: entidades Rol correspondientes a los nombres enviados.
        Set<Rol> nuevosRoles = resolverRoles(req.roles());

        // cambiaRoles: true si el conjunto de roles enviado es distinto al actual.
        // seDesactiva: true si estaba activo y ahora se pide activo = false.
        boolean cambiaRoles = !nombres(nuevosRoles).equals(nombres(u.getRoles()));
        boolean seDesactiva = u.isActivo() && !req.activo();

        // Regla: nadie modifica sus propios roles ni se desactiva a sí mismo.
        if (u.getNombreUsuario().equals(nombreUsuarioActor) && (cambiaRoles || seDesactiva)) {
            throw new ReglaNegocioException(
                    "No puede modificar sus propios roles ni desactivarse; debe hacerlo otro administrador");
        }

        // Regla: siempre debe quedar al menos un administrador activo.
        boolean dejaDeSerAdmin = u.esAdministradorActivo()
                && (seDesactiva || nuevosRoles.stream().noneMatch(r -> r.getNombre().equals(Rol.ADMINISTRADOR)));
        if (dejaDeSerAdmin && usuarioRepository.contarAdministradoresActivos() <= 1) {
            throw new ReglaNegocioException("No se puede quitar el rol ni desactivar al último administrador activo");
        }

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(req.email(), id)) {
            throw new ReglaNegocioException("Ya existe otro usuario con el email '" + req.email() + "'");
        }

        u.setNombre(req.nombre());
        u.setApellido(req.apellido());
        u.setEmail(req.email());
        u.setActivo(req.activo());
        u.setRoles(nuevosRoles);
        // Solo se cambia la contraseña si se escribió una nueva.
        if (req.contrasena() != null && !req.contrasena().isBlank()) {
            u.setContrasena(passwordEncoder.encode(req.contrasena()));
        }
        return UsuarioResponse.de(u); // los cambios se guardan solos al terminar la transacción
    }

    /**
     * Elimina un usuario. No se permite eliminarse a uno mismo ni al último administrador activo.
     *
     * @param nombreUsuarioActor usuario que hace la petición (sale del token).
     */
    @Transactional
    public void eliminar(Long id, String nombreUsuarioActor) {
        Usuario u = buscar(id);
        if (u.getNombreUsuario().equals(nombreUsuarioActor)) {
            throw new ReglaNegocioException("No puede eliminar su propio usuario");
        }
        if (u.esAdministradorActivo() && usuarioRepository.contarAdministradoresActivos() <= 1) {
            throw new ReglaNegocioException("No se puede eliminar al último administrador activo");
        }
        usuarioRepository.delete(u);
    }

    /** Busca la entidad o lanza 404. */
    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    /**
     * Convierte los nombres de rol recibidos en entidades Rol.
     * Si alguno no existe, la cantidad encontrada no coincide y se rechaza la petición.
     */
    private Set<Rol> resolverRoles(Set<String> nombres) {
        List<Rol> roles = rolRepository.findByNombreIn(nombres);
        if (roles.size() != nombres.size()) {
            throw new ReglaNegocioException("Rol inexistente. Roles válidos: "
                    + Rol.ADMINISTRADOR + ", " + Rol.GESTOR_INVENTARIO + ", " + Rol.GESTOR_MEMBRESIAS);
        }
        return new HashSet<>(roles);
    }

    /** Extrae los nombres de un conjunto de roles (para comparar conjuntos por nombre). */
    private Set<String> nombres(Set<Rol> roles) {
        Set<String> s = new HashSet<>();
        roles.forEach(r -> s.add(r.getNombre()));
        return s;
    }
}
