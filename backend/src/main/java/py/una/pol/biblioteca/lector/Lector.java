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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lector")
    private Long id;

    /** Generado por el sistema con la secuencia lector_numero_socio_seq (ej.: S-1000). */
    private String numeroSocio;

    private String nombre;

    private String apellido;

    private String documento;

    private String email;

    private String telefono;

    private LocalDate fechaAlta;

    private boolean activo = true;
}
