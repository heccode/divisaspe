package pe.edu.utp.divisas.liquidacion;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DesembolsoRepository extends JpaRepository<Desembolso, String> {

    Optional<Desembolso> findFirstByOrdenIdOrderByFechaDesc(String ordenId);
}
