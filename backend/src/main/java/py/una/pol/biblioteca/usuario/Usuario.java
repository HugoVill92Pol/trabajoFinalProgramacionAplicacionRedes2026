package py.una.pol.biblioteca.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/** Persona del personal de la biblioteca que inicia sesión en el sistema. */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    /** Clave primaria (columna id_usuario), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    /** Nombre con el que inicia sesión (único). */
    private String nombreUsuario;

    /** Hash BCrypt de la contraseña; nunca la contraseña en texto plano. */
    private String contrasena;

    /** Nombre de la persona. */
    private String nombre;

    /** Apellido de la persona. */
    private String apellido;

    /** Correo electrónico (único, sin distinguir mayúsculas). */
    private String email;

    /** Si es false, el usuario no puede iniciar sesión (baja lógica). Por defecto true. */
    private boolean activo = true;

    /** Relación N:M con Rol a través de la tabla usuario_rol. Se carga siempre (son pocos roles). */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol"))
    private Set<Rol> roles = new HashSet<>();

    /** ¿Tiene el rol con ese nombre? */
    public boolean tieneRol(String nombreRol) {
        return roles.stream().anyMatch(r -> r.getNombre().equals(nombreRol));
    }

    /** true si está activo y es administrador. Se usa para no quedarse sin ningún admin en el sistema. */
    public boolean esAdministradorActivo() {
        return activo && tieneRol(Rol.ADMINISTRADOR);
    }
}
