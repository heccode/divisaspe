package pe.edu.utp.divisas.precios;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoliticaPreciosRepository extends JpaRepository<PoliticaPrecios, Long> {

    Optional<PoliticaPrecios> findFirstByOrderByIdAsc();
}
