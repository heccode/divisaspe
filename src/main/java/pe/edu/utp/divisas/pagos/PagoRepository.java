package pe.edu.utp.divisas.pagos;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, String> {

    List<Pago> findByOrdenIdOrderByFechaDesc(String ordenId);

    Optional<Pago> findByOrdenIdAndEstado(String ordenId, EstadoPago estado);
}
