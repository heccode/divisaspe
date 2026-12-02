package pe.edu.utp.divisas.comprobantes;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComprobanteRepository extends JpaRepository<Comprobante, String> {

    Optional<Comprobante> findByOrdenId(String ordenId);
}
