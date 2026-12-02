package pe.edu.utp.divisas.pagos;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstruccionPagoRepository extends JpaRepository<InstruccionPago, String> {

    Optional<InstruccionPago> findByOrdenId(String ordenId);
}
