package py.una.pol.biblioteca.lector;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Persona asociada a la biblioteca que toma libros en préstamo. No inicia sesión en el sistema. */
@Entity
@Table(name = "lector")
@Getter
@Setter
@NoArgsConstructor
public class Lector {

    /** Clave primaria (columna id_lector), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lector")
    private Long id;

    /** Generado por el sistema con la secuencia lector_numero_socio_seq (ej.: S-1000). */
    private String numeroSocio;

    /** Nombre del lector. */
    private String nombre;

    /** Apellido del lector. */
    private String apellido;

    /** Número de documento de identidad (único). */
    private String documento;

    /** Email de contacto (opcional). */
    private String email;

    /** Teléfono de contacto (opcional). */
    private String telefono;

    /** Fecha en que se registró como lector. */
    private LocalDate fechaAlta;

    /** Si es false, el lector está dado de baja. Por defecto true. */
    private boolean activo = true;
}
