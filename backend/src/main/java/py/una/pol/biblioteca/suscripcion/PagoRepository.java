package py.una.pol.biblioteca.suscripcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acceso a la tabla pago (Spring Data JPA genera la implementación). */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    /** Pagos de una suscripción, del más reciente al más antiguo. */
    List<Pago> findBySuscripcionIdOrderByFechaPagoDescIdDesc(Long suscripcionId);
}
