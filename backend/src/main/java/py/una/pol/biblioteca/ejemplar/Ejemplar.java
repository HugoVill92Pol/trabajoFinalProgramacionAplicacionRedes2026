package py.una.pol.biblioteca.ejemplar;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import py.una.pol.biblioteca.bloque.Bloque;
import py.una.pol.biblioteca.common.ReglaNegocioException;
import py.una.pol.biblioteca.libro.Libro;

import java.time.LocalDate;

/**
 * Copia física de un libro; es lo que se presta.
 * Los cambios de estado se hacen solo con los métodos de esta clase, que validan las transiciones
 * permitidas por la definición del proyecto. Por eso el estado, el bloque y la fila no tienen setter público.
 */
@Entity
@Table(name = "ejemplar")
@Getter
@NoArgsConstructor
public class Ejemplar {

    /** Clave primaria (columna id_ejemplar), generada por la base. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ejemplar")
    private Long id;

    /** Código único visible de la copia (el de la etiqueta); se usa para registrar préstamos. */
    @Setter
    private String codigo;

    /**
     * Libro al que pertenece esta copia. @ManyToOne: muchos ejemplares -> un libro (columna id_libro).
     * LAZY: el libro no se carga de la base hasta que se lo usa por primera vez.
     */
    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_libro")
    private Libro libro;

    /** Bloque donde está guardado; null si está pendiente de ubicación o retirado. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bloque")
    private Bloque bloque;

    /** Número de fila dentro del bloque; null si no está ubicado. */
    private Integer fila;

    /** Estado actual. EnumType.STRING: se guarda el nombre ("DISPONIBLE") y no un número. */
    @Enumerated(EnumType.STRING)
    private EstadoEjemplar estado = EstadoEjemplar.PENDIENTE_UBICACION;

    /** Si está pendiente: por qué no se pudo ubicar. null en los demás casos. */
    @Enumerated(EnumType.STRING)
    private MotivoSinUbicar motivoSinUbicar;

    /** Fecha en que la copia se registró en la biblioteca. */
    @Setter
    private LocalDate fechaIngreso;

    // ---------------- Transiciones de estado ----------------

    /** PENDIENTE_UBICACION → DISPONIBLE, en el bloque y fila indicados. */
    public void ubicar(Bloque bloque, int fila) {
        exigirEstado(EstadoEjemplar.PENDIENTE_UBICACION, "ubicar");
        this.bloque = bloque;
        this.fila = fila;
        this.motivoSinUbicar = null;
        this.estado = EstadoEjemplar.DISPONIBLE;
    }

    /** Sigue PENDIENTE_UBICACION; se registra el motivo. */
    public void quedarPendiente(MotivoSinUbicar motivo) {
        exigirEstado(EstadoEjemplar.PENDIENTE_UBICACION, "dejar pendiente");
        this.motivoSinUbicar = motivo;
    }

    /** DISPONIBLE → PRESTADO. Conserva bloque y fila (el lugar queda reservado). */
    public void prestar() {
        exigirEstado(EstadoEjemplar.DISPONIBLE, "prestar");
        this.estado = EstadoEjemplar.PRESTADO;
    }

    /** PRESTADO → DISPONIBLE, o → DANADO si volvió dañado. */
    public void devolver(boolean volvioDanado) {
        exigirEstado(EstadoEjemplar.PRESTADO, "devolver");
        this.estado = volvioDanado ? EstadoEjemplar.DANADO : EstadoEjemplar.DISPONIBLE;
    }

    /** DISPONIBLE → DANADO. Sigue ocupando su lugar hasta que se retire. */
    public void marcarDanado() {
        exigirEstado(EstadoEjemplar.DISPONIBLE, "marcar como dañado");
        this.estado = EstadoEjemplar.DANADO;
    }

    /** DANADO o PENDIENTE_UBICACION → RETIRADO. Libera su lugar en la fila. */
    public void retirar() {
        if (estado != EstadoEjemplar.DANADO && estado != EstadoEjemplar.PENDIENTE_UBICACION) {
            throw new ReglaNegocioException("Solo se puede retirar un ejemplar dañado o pendiente de ubicación (estado actual: "
                    + estado + ")");
        }
        this.bloque = null;
        this.fila = null;
        this.motivoSinUbicar = null;
        this.estado = EstadoEjemplar.RETIRADO;
    }

    /**
     * Valida que el ejemplar esté en el estado requerido antes de una transición;
     * si no, lanza ReglaNegocioException (409) con un mensaje explicativo.
     *
     * @param requerido estado en el que debe estar.
     * @param accion    texto de la acción, para el mensaje (ej "prestar").
     */
    private void exigirEstado(EstadoEjemplar requerido, String accion) {
        if (estado != requerido) {
            throw new ReglaNegocioException("No se puede " + accion + " el ejemplar " + codigo
                    + ": su estado es " + estado + " y debe ser " + requerido);
        }
    }
}
