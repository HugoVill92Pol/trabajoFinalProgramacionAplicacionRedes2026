package py.una.pol.biblioteca.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Rol fijo del sistema. Los roles se crean con la migración V2 y no se modifican desde la API,
 * por eso esta entidad no tiene setters.
 */
@Entity
@Table(name = "rol")
@Getter
@NoArgsConstructor
public class Rol {

    // Nombres de los roles como constantes, para no escribir el texto a mano en SecurityConfig y servicios.
    /** Acceso total, incluida la gestión de usuarios. */
    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    /** Gestiona libros, bloques y ejemplares. */
    public static final String GESTOR_INVENTARIO = "GESTOR_INVENTARIO";
    /** Gestiona lectores, planes, suscripciones y préstamos. */
    public static final String GESTOR_MEMBRESIAS = "GESTOR_MEMBRESIAS";

    /** Clave primaria (columna id_rol), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long id;

    /** Nombre del rol (uno de los tres de arriba). */
    private String nombre;

    /** Descripción legible para mostrar en el formulario de usuarios. */
    private String descripcion;
}
