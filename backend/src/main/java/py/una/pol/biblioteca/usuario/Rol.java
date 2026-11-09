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

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String GESTOR_INVENTARIO = "GESTOR_INVENTARIO";
    public static final String GESTOR_MEMBRESIAS = "GESTOR_MEMBRESIAS";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long id;

    private String nombre;

    private String descripcion;
}
